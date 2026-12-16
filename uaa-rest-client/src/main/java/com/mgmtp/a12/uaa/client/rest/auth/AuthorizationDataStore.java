// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth;

/**
 * Main interface for storing {@link AuthorizationData} used for authentication.
 *
 */
public interface AuthorizationDataStore {

	AuthorizationData getAuthorizationData();

	void setAuthorizationData(AuthorizationData authorizationData);

	void cleanUpAuthorizationStore();

}
