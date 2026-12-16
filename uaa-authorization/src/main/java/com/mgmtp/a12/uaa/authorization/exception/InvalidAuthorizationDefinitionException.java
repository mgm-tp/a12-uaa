// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.exception;

public class InvalidAuthorizationDefinitionException extends RuntimeException {

	private static final String DEFAULT_MESSAGE = "Invalid Authorization Definition files, please check the log.";

	public InvalidAuthorizationDefinitionException() {
		super(DEFAULT_MESSAGE);
	}

	public InvalidAuthorizationDefinitionException(String message) {
		super(message);
	}

	public InvalidAuthorizationDefinitionException(String message, Throwable cause) {
		super(message, cause);
	}
}
