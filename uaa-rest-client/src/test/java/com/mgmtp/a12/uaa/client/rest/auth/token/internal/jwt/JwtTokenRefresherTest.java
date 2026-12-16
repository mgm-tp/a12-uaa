// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.token.internal.jwt;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClient;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.internal.data.AuthorizeData;
import com.mgmtp.a12.uaa.client.rest.auth.internal.data.TokenData;
import com.mgmtp.a12.uaa.client.rest.auth.internal.store.AtomicAuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;
import com.mgmtp.a12.uaa.client.rest.config.common.UrlProperty;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientAuthenticationProperties;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class JwtTokenRefresherTest {

	private JwtTokenRefresher jwtTokenRefresher;
	private UAARestClientProperties uaaRestClientProperties;
	private AuthorizationData authorizationData;
	private AuthorizationDataStore authorizationDataStore;
	@Mock
	private RestClient restClient;
	@Mock
	private RestClient.RequestBodyUriSpec requestBodyUriSpec;
	@Mock
	private RestClient.RequestBodySpec requestBodySpec;
	@Mock
	private RestClient.ResponseSpec authorizeResponseSpec;
	@Mock
	private RestClient.ResponseSpec tokenResponseSpec;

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
		uaaRestClientProperties.setAuthenticationConfiguration(authConfiguration);

		authorizationDataStore = new AtomicAuthorizationDataStore();
		authorizationData = new AuthorizationData("tokenData", TokenType.BEARER, "sessionData", 50);
		authorizationDataStore.setAuthorizationData(authorizationData);
		jwtTokenRefresher = new JwtTokenRefresher(uaaRestClientProperties, authorizationDataStore);
		ReflectionTestUtils.setField(jwtTokenRefresher, "restClient", restClient);

		AuthorizeData authorizeData = new AuthorizeData();
		authorizeData.setState("state");
		authorizeData.setCode("code");
		TokenData tokenData = new TokenData();
		tokenData.setAccessToken("newTokenData");
		tokenData.setTokenRenewInSeconds("50");

		// Setup mock chain for RestClient fluent API
		Mockito.when(restClient.post()).thenReturn(requestBodyUriSpec);
		Mockito.when(requestBodyUriSpec.uri(Mockito.anyString())).thenReturn(requestBodySpec);
		Mockito.when(requestBodySpec.contentType(Mockito.any())).thenReturn(requestBodySpec);
		Mockito.doReturn(requestBodySpec).when(requestBodySpec).body(Mockito.anyString());
		Mockito.doReturn(requestBodySpec).when(requestBodySpec).body(Mockito.<Object>any());

		// Return different response specs for sequential calls
		Mockito.when(requestBodySpec.retrieve())
			.thenReturn(authorizeResponseSpec)
			.thenReturn(tokenResponseSpec);

		// Setup response for authorize call
		Mockito.when(authorizeResponseSpec.body(AuthorizeData.class)).thenReturn(authorizeData);

		// Setup response for token call
		Mockito.when(tokenResponseSpec.body(TokenData.class)).thenReturn(tokenData);
	}

	@Test
	void refreshTokenTestSuccessful() throws Exception {
		//Verify that authorizationData in the store is an old token.
		AuthorizationData oldAuthorizationData = authorizationDataStore.getAuthorizationData();
		Assertions.assertNotNull(oldAuthorizationData);
		Assertions.assertTrue(authorizationData.equals(oldAuthorizationData));

		jwtTokenRefresher.refreshAuthorizationData();

		//Verify that authorizationData in the store is a new token.
		AuthorizationData newAuthorizationData = authorizationDataStore.getAuthorizationData();
		Assertions.assertNotEquals(oldAuthorizationData.hashCode(), newAuthorizationData.hashCode());
		Assertions.assertFalse(authorizationData.equals(newAuthorizationData));
		Assertions.assertEquals("newTokenData", newAuthorizationData.getAuthenticationToken());
		//Verify that the new authorizationData still kept both authenticationTokenType and sessionId.
		Assertions.assertEquals(authorizationData.getAuthenticationTokenType(), newAuthorizationData.getAuthenticationTokenType());
		Assertions.assertEquals(authorizationData.getSessionId(), newAuthorizationData.getSessionId());
		Assertions.assertEquals(authorizationData.getUniqueUserIdentification(), newAuthorizationData.getUniqueUserIdentification());
	}

}