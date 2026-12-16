// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.exception;

import org.springframework.security.access.AccessDeniedException;

import com.mgmtp.a12.uaa.authorization.model.Permission;

public class DuplicatePermissionException extends AccessDeniedException {

	public DuplicatePermissionException(Permission permission1, Permission permission2) {
		super("Duplicate Permissions by name [%s] and [%s]".formatted(permission1, permission2));
	}

}
