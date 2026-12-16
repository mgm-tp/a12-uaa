// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal.delegated;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.internal.store.ThreadLocalAuthorizationDataStore;

public class AuthorizationDataHolder {

	private static AuthorizationDataStore credentialsContext = new ThreadLocalAuthorizationDataStore();

	public static AuthorizationDataStore getCredentialContext() {
		return credentialsContext;
	}

}
