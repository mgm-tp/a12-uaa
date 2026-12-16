// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.token.internal;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;

import org.htmlunit.FailingHttpStatusCodeException;
import org.htmlunit.HttpMethod;
import org.htmlunit.Page;
import org.htmlunit.WebClient;
import org.htmlunit.WebRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.util.Assert;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.TokenAcquirer;
import com.mgmtp.a12.uaa.client.rest.auth.TokenRefresher;
import com.mgmtp.a12.uaa.client.rest.auth.internal.WebClientFactory;
import com.mgmtp.a12.uaa.client.rest.auth.internal.locator.AuthorizationDataLocator;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;

public abstract class UAAHttpTokenAcquirer implements TokenAcquirer {

	private static final Logger LOGGER = LoggerFactory.getLogger(UAAHttpTokenAcquirer.class);
	private static final Integer MAXIMUM_RETRIES = 2;

	private AuthorizationDataStore authorizationDataStore;
	private AuthorizationDataLocator<Page> authorizationDataLocator;
	private TokenRefresher tokenRefresher;
	private RefreshTokenScheduler refreshTokenScheduler;

	protected UAARestClientProperties uaaRestClientProperties;

	public UAAHttpTokenAcquirer(UAARestClientProperties uaaRestClientProperties, AuthorizationDataStore authorizationDataStore,
		AuthorizationDataLocator<Page> authorizationDataLocator,
		TokenRefresher tokenRefresher, RefreshTokenScheduler refreshTokenScheduler) {
		this.uaaRestClientProperties = uaaRestClientProperties;
		this.authorizationDataStore = authorizationDataStore;
		this.authorizationDataLocator = authorizationDataLocator;
		this.tokenRefresher = tokenRefresher;
		this.refreshTokenScheduler = refreshTokenScheduler;
	}

	protected WebClient createWebClient() {
		// Breaking change adapting following https://github.com/HtmlUnit/htmlunit/issues/627
		return WebClientFactory.createWebClient();
	}

	private void scheduleTokenRenewal(AuthorizationData authorizationData) {
		try {
			refreshTokenScheduler.scheduleTokenRenewal(tokenRefresher, authorizationDataStore, authorizationData.getTokenRenewInSeconds(), MAXIMUM_RETRIES);
		} catch (RuntimeException e) {
			LOGGER.error("The token has been acquired, but its renewal could not be scheduled. "
				+ "The token stays valid and will not be renewed automatically.", e);
		}
	}

	protected abstract Request createLoginRequest() throws MalformedURLException;

	protected abstract LogoutConfig getLogoutConfig();

	protected Request createLogoutRequest(AuthorizationData authorizationData) throws MalformedURLException {
		LogoutConfig logoutConfig = getLogoutConfig();
		if (logoutConfig == null) {
			return null;
		}
		URL logoutUrl = new URL(getFullUrlWithUaaBasePrefix(logoutConfig.getRelativeLogoutUrl()));
		WebRequest logoutRequest = new WebRequest(logoutUrl, logoutConfig.getMethod());
		logoutRequest.setAdditionalHeader(HttpHeaders.AUTHORIZATION,
			"%s %s".formatted(authorizationData.getAuthenticationTokenType().getTypeName(), authorizationData.getAuthenticationToken()));
		logoutRequest.setAdditionalHeader("Accept", "*/*");
		return new Request.Builder(logoutRequest).build();
	}

	@Override
	public AuthorizationData acquireToken() {
		String loginUrl = null;
		try (WebClient webClient = createWebClient()) {
			Request loginRequest = createLoginRequest();
			loginUrl = loginRequest.getRequest().getUrl().toExternalForm();
			LOGGER.info("Logging to server by URL [{}]", loginUrl);
			Page loginResponse = acquireTokenResponse(webClient, loginRequest);
			AuthorizationData authorizationData = extractAuthorizationData(loginResponse);
			scheduleTokenRenewal(authorizationData);
			return authorizationData;
		} catch (FailingHttpStatusCodeException | IOException e) {
			throw new IllegalStateException("Unable to login at the URL [%s] with the authentication type [%s]"
				.formatted(loginUrl, uaaRestClientProperties.getAuthenticationType()), e);
		}
	}

	@Override
	public void releaseToken(AuthorizationData authorizationData, HttpHeaders headers) {

		String logoutUrl = null;
		try (WebClient webClient = createWebClient()) {
			LogoutConfig logoutConfig = getLogoutConfig();
			if (logoutConfig == null) {
				return;
			}
			Request logoutRequest = createLogoutRequest(authorizationData);
			logoutUrl = String.valueOf(logoutRequest.getRequest().getUrl());
			LOGGER.info("Logout to server by URL [{}]", logoutUrl);
			webClient.getPage(logoutRequest.getRequest());
		} catch (FailingHttpStatusCodeException | IOException e) {
			throw new IllegalStateException("Unable to logout at the URL [%s] with the authentication type [%s]"
				.formatted(logoutUrl, uaaRestClientProperties.getAuthenticationType()), e);
		}

	}

	protected Page acquireTokenResponse(WebClient webClient, Request loginRequest) throws FailingHttpStatusCodeException, IOException {
		Page loginResponsePage = webClient.getPage(loginRequest.getRequest());
		if (HttpStatus.OK.value() != loginResponsePage.getWebResponse().getStatusCode()) {
			throw new RuntimeException("Unable to login response %s:%s".formatted(loginResponsePage.getWebResponse().getStatusCode(),
				loginResponsePage.getWebResponse().getStatusMessage()));
		}
		return loginResponsePage;
	}

	protected AuthorizationData extractAuthorizationData(Page loginResponsePage) {
		AuthorizationData authorizationData = authorizationDataLocator.convert(loginResponsePage);
		Assert.isTrue(authorizationData.isValid(), "The authorization data is not valid.");
		LOGGER.info("Login successful and token has been acquired.");
		return authorizationData;
	}

	protected String getFullUrlWithUaaBasePrefix(String relativeUrl) {
		String uaaBaseUrl = uaaRestClientProperties.getUaaBase().getUrl();
		return URLUtils.getFullUrl(uaaBaseUrl, relativeUrl);
	}

	public static class LogoutConfig {

		private String relativeLogoutUrl;
		private HttpMethod method;

		public LogoutConfig(String relativeLogoutUrl, HttpMethod method) {
			this.relativeLogoutUrl = relativeLogoutUrl;
			this.method = method;
		}

		public String getRelativeLogoutUrl() {
			return relativeLogoutUrl;
		}

		public HttpMethod getMethod() {
			return method;
		}

	}
}
