// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal.store;

import java.util.Collections;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class DelegatingAuthorizationDataStoreTest {

	private AtomicAuthorizationDataStore atomicAuthorizationDataStore = new AtomicAuthorizationDataStore();
	private ThreadLocalAuthorizationDataStore threadLocalAuthorizationDataStore = new ThreadLocalAuthorizationDataStore();
	private DelegatingAuthorizationDataStore dataStore;
	private AuthorizationData authData;

	@BeforeAll
	void setUp() {
		authData = new AuthorizationData("tokenData", TokenType.BEARER, "sessionData", 99999);
	}

	@Test
	public void serializableStoreTestAtomicSuccessful() {
		atomicAuthorizationDataStore.setAuthorizationData(authData);
		dataStore = new DelegatingAuthorizationDataStore(Collections.singletonList(atomicAuthorizationDataStore));
		serializableStoreTestSuccessful();
	}

	@Test
	public void serializableStoreTestThreadLocalSuccessful() {
		threadLocalAuthorizationDataStore.setAuthorizationData(authData);
		dataStore = new DelegatingAuthorizationDataStore(Collections.singletonList(threadLocalAuthorizationDataStore));
		serializableStoreTestSuccessful();
	}

	@Test
	public void serializableStoreTestWithEmptyAuthorizationData() {
		dataStore = new DelegatingAuthorizationDataStore(Collections.emptyList());

		AuthorizationData authorizationData = dataStore.getAuthorizationData();

		Assertions.assertNull(authorizationData);
	}

	private void serializableStoreTestSuccessful() {
		dataStore.setAuthorizationData(authData);

		AuthorizationData authorizationData = dataStore.getAuthorizationData();
		authorizationData.validate();

		Assertions.assertNotNull(authorizationData);
		Assertions.assertTrue(authData.equals(authorizationData));

		dataStore.cleanUpAuthorizationStore();
	}

}