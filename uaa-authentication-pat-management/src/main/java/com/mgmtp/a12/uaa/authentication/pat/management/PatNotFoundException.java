// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.management;

/**
 * Thrown when a token is unknown <em>or</em> not owned by the caller. Both cases map to the same 404 response so a
 * caller cannot enumerate foreign token ids.
 */
public class PatNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public PatNotFoundException(String message) {
		super(message);
	}
}
