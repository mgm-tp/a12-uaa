// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal;

import java.util.Optional;

import org.springframework.http.HttpHeaders;

import com.mgmtp.a12.uaa.client.rest.auth.AuthenticationHandler;
import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.DelegatingAuthenticationFilter;
import com.mgmtp.a12.uaa.client.rest.auth.internal.delegated.AuthorizationDataHolder;

/**
 * This is implementation is used when the authentication is delegated to other service.
 * You might use {@link DelegatingAuthenticationFilter} to propagate credential context
 *
 */
public class DelegatedAuthenticationHandler implements AuthenticationHandler {

	@Override
	public AuthorizationData authenticate() {
		AuthorizationDataStore authDataHolder = AuthorizationDataHolder.getCredentialContext();
		return Optional.ofNullable(authDataHolder).map(AuthorizationDataStore::getAuthorizationData).orElse(null);
	}

	@Override
	public void logout(HttpHeaders headers) {
		AuthorizationDataStore authDataHolder = AuthorizationDataHolder.getCredentialContext();
		authDataHolder.cleanUpAuthorizationStore();
	}

}
