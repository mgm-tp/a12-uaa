// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth;

/**
 * Refresh authorization token before it's expiration.
 *
 * Implementation is responsible for complete refresh flow and setting the data into {@link AuthorizationDataStore}.
 *
 */
public interface TokenRefresher {

	default AuthorizationData refreshAuthorizationData() throws Exception {
		return null;
	}

}
