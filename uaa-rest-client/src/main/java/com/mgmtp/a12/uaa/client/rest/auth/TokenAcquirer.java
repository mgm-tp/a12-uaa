// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth;

import org.springframework.http.HttpHeaders;

/**
 * The implementation of the interface must implement complete login flow for given authorization type and return extracted authorization data from a response.
 *
 */
public interface TokenAcquirer {

	AuthorizationData acquireToken();

	void releaseToken(AuthorizationData authorizationData, HttpHeaders hedars);

}
