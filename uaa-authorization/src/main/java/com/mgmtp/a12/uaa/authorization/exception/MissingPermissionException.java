// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.exception;

import org.springframework.security.access.AccessDeniedException;

public class MissingPermissionException extends AccessDeniedException {

	public MissingPermissionException(String scopeName) {
		super("Unable to find Permission named [%s]".formatted(scopeName));
	}

}
