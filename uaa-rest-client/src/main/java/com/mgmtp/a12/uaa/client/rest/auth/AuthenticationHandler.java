// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth;

import org.springframework.http.HttpHeaders;

/**
 * Handle authentication of the client. Implementation is responsible for getting the user from a proper source
 * as well as for proper caching and auth. validation. 
 *
 * During the implementation keep in mind that authentication is quite expensive process and it should be cached as long as possible.
 *
 */
public interface AuthenticationHandler {

	/**
	 * Authenticate the user.
	 * @return AuthorizationData
	 */
	AuthorizationData authenticate();

	/**
	 * Perform logout handling. It accepts prepared auth and possibly other necessary headers.
	 * @param headers of HTTP request
	 */
	void logout(HttpHeaders headers);

}
