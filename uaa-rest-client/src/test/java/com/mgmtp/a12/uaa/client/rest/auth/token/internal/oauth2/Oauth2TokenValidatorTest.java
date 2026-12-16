// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.token.internal.oauth2;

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
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import com.mgmtp.a12.uaa.client.rest.auth.token.internal.URLUtils;
import com.mgmtp.a12.uaa.client.rest.config.properties.OidcProperties;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class Oauth2TokenValidatorTest {

	@Mock
	private RestClient restClient;
	@Mock
	private RestClient.RequestHeadersUriSpec requestHeadersUriSpec;
	@Mock
	private RestClient.RequestHeadersSpec validRequestHeadersSpec;
	@Mock
	private RestClient.RequestHeadersSpec invalidRequestHeadersSpec;
	@Mock
	private RestClient.ResponseSpec validResponseSpec;
	@Mock
	private RestClient.ResponseSpec invalidResponseSpec;

	private Oauth2TokenValidator oauth2TokenValidator = new Oauth2TokenValidator(new OidcProperties.ConfidentialClientProperties());
	private MockedStatic<URLUtils> urlUtilsMockedStatic;

	@BeforeEach
	void setUp() {
		urlUtilsMockedStatic = Mockito.mockStatic(URLUtils.class);
		urlUtilsMockedStatic.when(() -> URLUtils.getIdpBaseUrl(Mockito.any())).thenReturn("http://localhost:9090/realms/UAARealm/protocol/openid-connect");
		urlUtilsMockedStatic.when(() -> URLUtils.getFullUrl(Mockito.any(), Mockito.any()))
			.thenReturn("http://localhost:9090/realms/UAARealm/protocol/openid-connect/userinfo");

		Mockito.when(restClient.get()).thenReturn(requestHeadersUriSpec);
		Mockito.when(requestHeadersUriSpec.uri(Mockito.anyString())).thenReturn(validRequestHeadersSpec);

		// Valid token setup
		Mockito.when(validRequestHeadersSpec.header(Mockito.eq("Authorization"), Mockito.eq("Bearer valid"))).thenReturn(validRequestHeadersSpec);
		Mockito.when(validRequestHeadersSpec.retrieve()).thenReturn(validResponseSpec);
		Mockito.when(validResponseSpec.toBodilessEntity()).thenReturn(ResponseEntity.ok().build());

		// Invalid token setup
		Mockito.when(validRequestHeadersSpec.header(Mockito.eq("Authorization"), Mockito.eq("Bearer invalid"))).thenReturn(invalidRequestHeadersSpec);
		Mockito.when(invalidRequestHeadersSpec.retrieve()).thenReturn(invalidResponseSpec);
		Mockito.when(invalidResponseSpec.toBodilessEntity()).thenThrow(new HttpClientErrorException(HttpStatus.UNAUTHORIZED));

		ReflectionTestUtils.setField(oauth2TokenValidator, "restClient", restClient);
	}

	@AfterEach
	void terDown() {
		urlUtilsMockedStatic.close();
	}

	@Test
	public void validToken() {
		boolean tokenValid = oauth2TokenValidator.isTokenValid("valid");
		Assertions.assertTrue(tokenValid);
	}

	@Test
	public void invalidToken() {
		boolean tokenValid = oauth2TokenValidator.isTokenValid("invalid");
		Assertions.assertFalse(tokenValid);
	}

}
