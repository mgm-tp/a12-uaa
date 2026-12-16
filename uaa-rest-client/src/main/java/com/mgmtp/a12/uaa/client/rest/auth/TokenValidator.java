// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth;

/**
 * Initiate token validation on system bootstrap. The validation is provided on server side.  
 *
 */
public interface TokenValidator {

	boolean isTokenValid(String token);
}
