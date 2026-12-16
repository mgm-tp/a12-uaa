// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal;

import java.util.LinkedList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.TokenAcquirer;
import com.mgmtp.a12.uaa.client.rest.auth.internal.store.AtomicAuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.internal.store.DelegatingAuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.RefreshTokenScheduler;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;
import com.mgmtp.a12.uaa.client.rest.config.common.UrlProperty;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientAuthenticationProperties;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;

@ExtendWith(MockitoExtension.class)
public class SingleThreadAuthenticationHandlerTest {

	private SingleThreadAuthenticationHandler singleThreadAuthenticationHandler;
	private AuthorizationData authorizationData;
	private AuthorizationDataStore authorizationDataStore;
	private UAARestClientProperties uaaRestClientProperties;
	@Mock
	private TokenAcquirer tokenAcquirer;
	@Mock
	private RefreshTokenScheduler refreshTokenScheduler;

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
		authorizationData = new AuthorizationData("tokenData", TokenType.BEARER, "sessionData", 50);
	}

	@Test
	void authenticateTest() {
		AtomicAuthorizationDataStore authorizationDataAtomic = new AtomicAuthorizationDataStore();

		List<AuthorizationDataStore> stores = new LinkedList<>();
		stores.add(authorizationDataAtomic);
		authorizationDataStore = new DelegatingAuthorizationDataStore(stores);
		singleThreadAuthenticationHandler =
			new SingleThreadAuthenticationHandler(uaaRestClientProperties, authorizationDataStore, tokenAcquirer, refreshTokenScheduler);
		Assertions.assertNull(authorizationDataStore.getAuthorizationData());

		Mockito.when(tokenAcquirer.acquireToken()).thenReturn(authorizationData);

		AuthorizationData authenticate = singleThreadAuthenticationHandler.authenticate();

		Assertions.assertNotNull(authorizationDataStore.getAuthorizationData());
		Assertions.assertTrue(authorizationDataStore.getAuthorizationData().equals(authenticate));
	}

	@Test
	void logoutTest() {
		AtomicAuthorizationDataStore authorizationDataAtomic = new AtomicAuthorizationDataStore();
		authorizationDataAtomic.setAuthorizationData(authorizationData);

		List<AuthorizationDataStore> stores = new LinkedList<>();
		stores.add(authorizationDataAtomic);
		authorizationDataStore = new DelegatingAuthorizationDataStore(stores);
		singleThreadAuthenticationHandler =
			new SingleThreadAuthenticationHandler(uaaRestClientProperties, authorizationDataStore, tokenAcquirer, refreshTokenScheduler);
		Assertions.assertNotNull(authorizationDataStore.getAuthorizationData());

		singleThreadAuthenticationHandler.logout(new HttpHeaders());

		Mockito.verify(refreshTokenScheduler, Mockito.atLeastOnce()).stopTokenRenewal();
	}

}