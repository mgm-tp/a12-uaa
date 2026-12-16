// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.exception;

public class FlushingException extends RuntimeException {

	public FlushingException(Throwable cause) {
		super("Cannot flush the collected data to the storage", cause);
	}

	public FlushingException(String message, Throwable cause) {
		super(message, cause);
	}
}
