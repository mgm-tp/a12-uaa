// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.backend;

import jakarta.inject.Inject;

import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authorization.AuthorizationService;
import com.mgmtp.a12.uaa.authorization.model.Permission;
import com.mgmtp.a12.uaa.authorization.security.PermissionCheckResult;

@Component
public class RegularService {

	@Inject
	private AuthorizationService authorizationService;

	public boolean executePermissionCheckInJava() {
		PermissionCheckResult<Permission> checkPermissions = authorizationService.checkPermissions(null, "Java Scope");
		return checkPermissions.isPassed();
	}

}
