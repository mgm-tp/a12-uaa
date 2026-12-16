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
import org.htmlunit.WebResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.TokenRefresher;
import com.mgmtp.a12.uaa.client.rest.auth.internal.WebClientFactory;
import com.mgmtp.a12.uaa.client.rest.auth.internal.locator.AuthorizationDataLocator;
import com.mgmtp.a12.uaa.client.rest.auth.internal.store.AtomicAuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.config.common.UrlProperty;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientAuthenticationProperties;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class UAAHttpTokenAcquirerTest {

	private static final String LOGIN_URI = "http://localhost:8080/user/login";

	private UAAHttpTokenAcquirer uaaHttpTokenAcquirer;
	private UAARestClientProperties uaaRestClientProperties;
	@Mock
	private AuthorizationDataLocator<Page> authorizationDataLocator;
	@Mock
	private Page loginResponsePage;
	@Mock
	private static WebClient webClient;
	@Mock
	private WebResponse webResponse;
	@Mock
	private TokenRefresher tokenRefresher;
	private RefreshTokenScheduler refreshTokenScheduler;

	@BeforeEach
	void setUp() {
		refreshTokenScheduler = new RefreshTokenScheduler();
		uaaRestClientProperties = new UAARestClientProperties();
		uaaRestClientProperties.setUaaBase(new UrlProperty("http://localhost:8080/"));
		uaaRestClientProperties.setAuthorizationHeaderName("Authorization");
		uaaRestClientProperties.setGeneratedTokenHeaderName("access_token");
		uaaRestClientProperties.setGeneratedTokenRenewInSecondsHeaderName("token_renew_in_seconds");
		UAARestClientAuthenticationProperties authConfiguration = new UAARestClientAuthenticationProperties();
		authConfiguration.setUsername("admin");
		authConfiguration.setPassword("admin");
		authConfiguration.setLoginRelative(new UrlProperty("/user/login"));
		uaaRestClientProperties.setAuthenticationConfiguration(authConfiguration);
		uaaHttpTokenAcquirer = new TestUAAHttpTokenAcquirer(uaaRestClientProperties, authorizationDataLocator, tokenRefresher, refreshTokenScheduler);
	}

	@AfterEach
	void tearDown() {
		refreshTokenScheduler.close();
	}

	@Test
	void acquireTokenTestSuccessful() throws IOException {
		AuthorizationData authorizationDataNew =
			new AuthorizationData("newTokenData", TokenType.BEARER, "sessionData", 50);
		//Mock static method
		try (MockedStatic<WebClientFactory> webClientFactoryMockedStatic = Mockito.mockStatic(WebClientFactory.class)) {
			webClientFactoryMockedStatic.when(WebClientFactory::createWebClient).thenReturn(webClient);
			//Reuse test
			acquireTokenResponseTestSuccessful();
			extractAuthorizationDataTestSuccessful();

			AuthorizationData authorizationData = uaaHttpTokenAcquirer.acquireToken();

			Assertions.assertTrue(authorizationData.equals(authorizationDataNew));
		}
	}

	// A token acquired by a successful login must survive a failure to register its renewal job.
	@Test
	void acquireTokenKeepsTheTokenWhenTheRenewalCannotBeScheduled() throws IOException {
		AuthorizationData authorizationDataNew =
			new AuthorizationData("newTokenData", TokenType.BEARER, "sessionData", 50);
		refreshTokenScheduler.close();

		try (MockedStatic<WebClientFactory> webClientFactoryMockedStatic = Mockito.mockStatic(WebClientFactory.class)) {
			webClientFactoryMockedStatic.when(WebClientFactory::createWebClient).thenReturn(webClient);
			acquireTokenResponseTestSuccessful();
			extractAuthorizationDataTestSuccessful();

			AuthorizationData authorizationData = uaaHttpTokenAcquirer.acquireToken();

			Assertions.assertEquals(authorizationDataNew, authorizationData);
		}
	}

	@Test
	void acquireTokenTestFail() throws IOException {
		//Mock static method.
		try (MockedStatic<WebClientFactory> webClientFactoryMockedStatic = Mockito.mockStatic(WebClientFactory.class)) {
			webClientFactoryMockedStatic.when(WebClientFactory::createWebClient).thenReturn(webClient);
			Mockito.when(webClient.getPage(Mockito.any(WebRequest.class))).thenThrow(FailingHttpStatusCodeException.class);

			RuntimeException runtimeException = Assertions.assertThrows(RuntimeException.class, () -> uaaHttpTokenAcquirer.acquireToken());

			Assertions.assertEquals("Unable to login at the URL [%s] with the authentication type [%s]"
				.formatted(LOGIN_URI, uaaRestClientProperties.getAuthenticationType()), runtimeException.getMessage());
		}
	}

	@Test
	void acquireTokenResponseTestSuccessful() throws IOException {
		Request loginRequest = uaaHttpTokenAcquirer.createLoginRequest();
		Mockito.when(webClient.getPage(Mockito.any(WebRequest.class))).thenReturn(loginResponsePage);
		Mockito.when(loginResponsePage.getWebResponse()).thenReturn(webResponse);
		Mockito.when(webResponse.getStatusCode()).thenReturn(HttpStatus.OK.value());

		Page page = uaaHttpTokenAcquirer.acquireTokenResponse(webClient, loginRequest);

		Assertions.assertEquals(HttpStatus.OK.value(), page.getWebResponse().getStatusCode());
	}

	@Test
	void acquireTokenResponseTestFail() throws IOException {
		Request loginRequest = uaaHttpTokenAcquirer.createLoginRequest();
		Mockito.when(webClient.getPage(Mockito.any(WebRequest.class))).thenReturn(loginResponsePage);
		Mockito.when(loginResponsePage.getWebResponse()).thenReturn(webResponse);
		Mockito.when(webResponse.getStatusCode()).thenReturn(HttpStatus.UNAUTHORIZED.value());
		Mockito.when(webResponse.getStatusMessage()).thenReturn(HttpStatus.UNAUTHORIZED.getReasonPhrase());

		RuntimeException runtimeException =
			Assertions.assertThrows(RuntimeException.class, () -> uaaHttpTokenAcquirer.acquireTokenResponse(webClient, loginRequest));
		Assertions.assertEquals("Unable to login response 401:Unauthorized", runtimeException.getMessage());
	}

	@Test
	void extractAuthorizationDataTestSuccessful() {
		AuthorizationData authorizationDataNew =
			new AuthorizationData("newTokenData", TokenType.BEARER, "sessionData", 50);
		Mockito.when(authorizationDataLocator.convert(loginResponsePage)).thenReturn(authorizationDataNew);

		AuthorizationData authorizationData = uaaHttpTokenAcquirer.extractAuthorizationData(loginResponsePage);

		Assertions.assertTrue(authorizationData.equals(authorizationDataNew));
	}

	@Test
	void getFullUrlTestSuccessful() {
		String fullUrl = uaaHttpTokenAcquirer.getFullUrlWithUaaBasePrefix(uaaRestClientProperties.getAuthenticationConfiguration().getLoginRelative().getUrl());
		Assertions.assertEquals(LOGIN_URI, fullUrl);
	}

	static class TestUAAHttpTokenAcquirer extends UAAHttpTokenAcquirer {

		public TestUAAHttpTokenAcquirer(UAARestClientProperties clientConfiguration,
			AuthorizationDataLocator<Page> authorizationDataLocator, TokenRefresher tokenRefresher, RefreshTokenScheduler refreshTokenScheduler) {
			super(clientConfiguration, new AtomicAuthorizationDataStore(), authorizationDataLocator, tokenRefresher, refreshTokenScheduler);
		}

		@Override
		protected Request createLoginRequest() throws MalformedURLException {
			WebRequest webRequest = new WebRequest(new URL(LOGIN_URI), HttpMethod.GET);
			return new Request.Builder(webRequest).build();
		}

		@Override
		protected LogoutConfig getLogoutConfig() {
			return new LogoutConfig("user/logout", HttpMethod.GET);
		}
	}

}