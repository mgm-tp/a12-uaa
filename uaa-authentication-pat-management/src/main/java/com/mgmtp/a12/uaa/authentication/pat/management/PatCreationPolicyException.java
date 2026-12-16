// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.management;

/**
 * Thrown by a {@link PatCreationPolicy} to reject a token creation. The message is surfaced to the caller, so it must
 * explain the violated constraint without leaking internals.
 */
public class PatCreationPolicyException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public PatCreationPolicyException(String message) {
		super(message);
	}

	public PatCreationPolicyException(String message, Throwable cause) {
		super(message, cause);
	}
}
