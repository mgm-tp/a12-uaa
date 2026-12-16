// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal.store;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationDataStore;

public class ThreadLocalAuthorizationDataStore implements AuthorizationDataStore {

	private ThreadLocal<AuthorizationData> threadLocalCredentialData = new ThreadLocal<>();

	@Override
	public AuthorizationData getAuthorizationData() {
		return threadLocalCredentialData.get();
	}

	@Override
	public void setAuthorizationData(AuthorizationData authorizationData) {
		threadLocalCredentialData.set(authorizationData);
	}

	@Override
	public void cleanUpAuthorizationStore() {
		threadLocalCredentialData.remove();
	}
}
