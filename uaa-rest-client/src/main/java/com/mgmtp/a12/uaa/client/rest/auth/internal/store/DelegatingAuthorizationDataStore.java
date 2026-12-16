// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal.store;

import java.util.List;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationDataStore;

public class DelegatingAuthorizationDataStore implements AuthorizationDataStore {

	private List<AuthorizationDataStore> authorizationStores;

	public DelegatingAuthorizationDataStore(List<AuthorizationDataStore> authorizationStores) {
		this.authorizationStores = authorizationStores;
	}

	@Override
	public AuthorizationData getAuthorizationData() {
		for (AuthorizationDataStore authorizationDataStore : authorizationStores) {
			AuthorizationData authorizationData = authorizationDataStore.getAuthorizationData();
			if (authorizationData != null) {
				return authorizationData;
			}
		}
		return null;
	}

	public void addAuthorizationStore(AuthorizationDataStore authorizationDataStore) {
		authorizationStores.add(authorizationDataStore);
	}

	@Override
	public void setAuthorizationData(AuthorizationData authorizationData) {
		authorizationStores.forEach(store -> store.setAuthorizationData(authorizationData));
	}

	@Override
	public void cleanUpAuthorizationStore() {
		authorizationStores.forEach(store -> store.cleanUpAuthorizationStore());
	}

}
