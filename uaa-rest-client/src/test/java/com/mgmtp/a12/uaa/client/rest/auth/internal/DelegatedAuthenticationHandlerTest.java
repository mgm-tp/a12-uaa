// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal;


import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.http.HttpHeaders;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.internal.delegated.AuthorizationDataHolder;
import com.mgmtp.a12.uaa.client.rest.auth.internal.store.ThreadLocalAuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;

public class DelegatedAuthenticationHandlerTest {

	private DelegatedAuthenticationHandler delegatedAuthenticationHandler = new DelegatedAuthenticationHandler();
	private AuthorizationDataStore credentialsContext = new ThreadLocalAuthorizationDataStore();
	private AuthorizationData authorizationData = new AuthorizationData("tokenData", TokenType.BEARER, "sessionData", 300);
	private MockedStatic<AuthorizationDataHolder> authorizationDataHolder;

	@BeforeEach
	void setUp() {
		credentialsContext.setAuthorizationData(authorizationData);
		authorizationDataHolder = Mockito.mockStatic(AuthorizationDataHolder.class);
		authorizationDataHolder.when(AuthorizationDataHolder::getCredentialContext).thenReturn(credentialsContext);
	}

	@AfterEach
	void tearDown() {
		authorizationDataHolder.close();
	}

	@Test
	void authenticateTest() {
		AuthorizationData authenticate = delegatedAuthenticationHandler.authenticate();

		Assertions.assertNotNull(AuthorizationDataHolder.getCredentialContext().getAuthorizationData());
		Assertions.assertTrue(AuthorizationDataHolder.getCredentialContext().getAuthorizationData().equals(authenticate));
	}

	@Test
	void logoutTest() {
		Assertions.assertNotNull(AuthorizationDataHolder.getCredentialContext().getAuthorizationData());

		delegatedAuthenticationHandler.logout(new HttpHeaders());

		Assertions.assertNull(AuthorizationDataHolder.getCredentialContext().getAuthorizationData());
	}

}