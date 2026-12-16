// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.core.AuthenticationException;

/**
 * Additional check run on a valid token before the authentication succeeds, for example an IP or scope restriction. All
 * beans of this type are executed; throwing rejects the authentication.
 */
public interface PatVerificationCheck {

	/**
	 * @param record the stored token record of the presented token
	 * @param request the current request
	 * @throws AuthenticationException to reject the authentication
	 */
	void check(PatTokenRecord record, HttpServletRequest request) throws AuthenticationException;
}
