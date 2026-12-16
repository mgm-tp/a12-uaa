// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal.store;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledFuture;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.TokenRefresher;
import com.mgmtp.a12.uaa.client.rest.auth.TokenValidator;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.RefreshTokenScheduler;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;

@TestInstance(Lifecycle.PER_CLASS)
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class PersistingAuthorizationDataStoreTest {

	private static final Path AUTH_FILE = Paths.get("auth.txt");
	@Mock
	private TokenValidator tokenValidator;
	@Mock
	private TokenRefresher tokenRefresher;
	@Mock
	private ScheduledFuture<AuthorizationData> renewalFuture;
	@Mock
	private RefreshTokenScheduler refreshTokenScheduler;
	private PersistingAuthorizationDataStore dataStore;
	private AuthorizationData authData;

	@BeforeEach
	void setUp() {
		authData = new AuthorizationData("tokenData", TokenType.BEARER, "sessionData", 99999);
		Mockito.when(tokenValidator.isTokenValid(Mockito.anyString())).thenReturn(true);
		dataStore = new PersistingAuthorizationDataStore(AUTH_FILE, tokenRefresher, tokenValidator, refreshTokenScheduler);
	}

	@AfterAll
	void cleanUp() throws Exception {
		Files.delete(AUTH_FILE);
	}

	@Test
	public void serializableStoreTestSuccessful() {
		Mockito.doReturn(renewalFuture).when(refreshTokenScheduler)
			.scheduleTokenRenewal(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.anyInt());

		dataStore.setAuthorizationData(authData);

		AuthorizationData authorizationData = dataStore.getAuthorizationData();
		authorizationData.validate();

		Assertions.assertNotNull(authorizationData);
		Assertions.assertTrue(authData.equals(authorizationData));

		dataStore.cleanUpAuthorizationStore();
	}

	// A stored token that is still valid must be returned even when its renewal cannot be scheduled.
	@Test
	public void serializableStoreKeepsTheTokenWhenTheRenewalCannotBeScheduled() {
		Mockito.doThrow(new RejectedExecutionException("scheduler is down")).when(refreshTokenScheduler)
			.scheduleTokenRenewal(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.anyInt());

		dataStore.setAuthorizationData(authData);

		AuthorizationData authorizationData = dataStore.getAuthorizationData();

		Assertions.assertNotNull(authorizationData);
		Assertions.assertEquals(authData, authorizationData);

		dataStore.cleanUpAuthorizationStore();
	}

	@Test
	public void serializableStoreTestInvalidToken() {
		Mockito.when(tokenValidator.isTokenValid(Mockito.anyString())).thenReturn(false);

		dataStore.setAuthorizationData(new AuthorizationData("tokenData", TokenType.BEARER, "sessionData", 300));

		AuthorizationData authorizationData = dataStore.getAuthorizationData();

		Assertions.assertNull(authorizationData);
	}

	@Test
	public void serializableStoreTestFileNotFound() {
		dataStore = new PersistingAuthorizationDataStore(Paths.get("fileNotFound.txt"), tokenRefresher, tokenValidator, refreshTokenScheduler);

		AuthorizationData authorizationData = dataStore.getAuthorizationData();

		Assertions.assertNull(authorizationData);

		dataStore.cleanUpAuthorizationStore();
	}

}
