// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.token.internal.jwt;

import java.net.MalformedURLException;

import org.apache.http.HttpHeaders;
import org.htmlunit.FormEncodingType;
import org.htmlunit.HttpMethod;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mgmtp.a12.uaa.client.rest.auth.TokenRefresher;
import com.mgmtp.a12.uaa.client.rest.auth.internal.store.AtomicAuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.RefreshTokenScheduler;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.Request;
import com.mgmtp.a12.uaa.client.rest.config.common.UrlProperty;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientAuthenticationProperties;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;

@ExtendWith(MockitoExtension.class)
public class LoginEndpointTokenAcquirerTest {

	private LoginEndpointTokenAcquirer loginEndpointTokenAcquirer;
	private UAARestClientProperties uaaRestClientProperties;
	@Mock
	private TokenRefresher tokenRefresher;

	@BeforeEach
	void setUp() {
		uaaRestClientProperties = new UAARestClientProperties();
		uaaRestClientProperties.setUaaBase(new UrlProperty("http://localhost:8080"));
		uaaRestClientProperties.setAuthorizationHeaderName("Authorization");
		uaaRestClientProperties.setGeneratedTokenHeaderName("access_token");
		uaaRestClientProperties.setGeneratedTokenRenewInSecondsHeaderName("token_renew_in_seconds");
		UAARestClientAuthenticationProperties authConfiguration = new UAARestClientAuthenticationProperties();
		authConfiguration.setUsername("admin");
		authConfiguration.setPassword("admin");
		authConfiguration.setLoginRelative(new UrlProperty("/user/login"));
		uaaRestClientProperties.setAuthenticationConfiguration(authConfiguration);
		loginEndpointTokenAcquirer = new LoginEndpointTokenAcquirer(uaaRestClientProperties, new AtomicAuthorizationDataStore(), tokenRefresher,
			Mockito.mock(RefreshTokenScheduler.class));
	}

	@Test
	void createLoginRequestTestSuccessful() throws MalformedURLException {
		Request loginRequest = loginEndpointTokenAcquirer.createLoginRequest();

		Assertions.assertEquals(HttpMethod.POST, loginRequest.getRequest().getHttpMethod());
		Assertions.assertEquals(FormEncodingType.URL_ENCODED, loginRequest.getRequest().getEncodingType());
		Assertions.assertEquals("http://localhost:8080/user/login", loginRequest.getRequest().getUrl().toString());
		Assertions.assertEquals("application/json", loginRequest.getRequest().getAdditionalHeader(HttpHeaders.CONTENT_TYPE));
		Assertions.assertEquals("{\"username\":\"admin\", \"password\":\"admin\"}", loginRequest.getRequest().getRequestBody());
	}

}