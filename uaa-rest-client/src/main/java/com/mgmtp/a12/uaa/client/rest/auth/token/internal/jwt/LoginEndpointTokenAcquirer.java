// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.token.internal.jwt;

import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;

import org.htmlunit.HttpMethod;
import org.htmlunit.WebRequest;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.TokenRefresher;
import com.mgmtp.a12.uaa.client.rest.auth.internal.locator.JWTResponseAuthorizationDataLocator;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.RefreshTokenScheduler;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.Request;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.UAAHttpTokenAcquirer;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientAuthenticationProperties;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;

public class LoginEndpointTokenAcquirer extends UAAHttpTokenAcquirer {

	private static final String LOGIN_REQUEST = "{\"username\":\"%s\", \"password\":\"%s\"}";
	private static final String LOGOUT_URL = "user/logout";

	public LoginEndpointTokenAcquirer(UAARestClientProperties clientConfiguration, AuthorizationDataStore authorizationDataStore,
		TokenRefresher tokenRefresher, RefreshTokenScheduler refreshTokenScheduler) {
		super(clientConfiguration, authorizationDataStore, new JWTResponseAuthorizationDataLocator(clientConfiguration.getGeneratedTokenHeaderName(),
			clientConfiguration.getGeneratedTokenRenewInSecondsHeaderName()), tokenRefresher, refreshTokenScheduler);
	}

	@Override
	protected Request createLoginRequest() throws MalformedURLException {
		UAARestClientAuthenticationProperties authenticationConfiguration = uaaRestClientProperties.getAuthenticationConfiguration();
		URL loginUrl = new URL(getFullUrlWithUaaBasePrefix(authenticationConfiguration.getLoginRelative().getUrl()));
		WebRequest request = new WebRequest(loginUrl, HttpMethod.POST);
		request.setAdditionalHeader("Content-Type", "application/json");
		request.setCharset(StandardCharsets.UTF_8);
		request.setRequestBody(LOGIN_REQUEST.formatted(authenticationConfiguration.getUsername(), authenticationConfiguration.getPassword()));
		return new Request.Builder(request).build();
	}

	@Override
	protected LogoutConfig getLogoutConfig() {
		return new LogoutConfig(LOGOUT_URL, HttpMethod.POST);
	}
}
