// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.backend;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authorization.AuthorizationContext;
import com.mgmtp.a12.uaa.authorization.AuthorizationContextHolder;
import com.mgmtp.a12.uaa.authorization.AuthorizationService;
import com.mgmtp.a12.uaa.authorization.model.Permission;
import com.mgmtp.a12.uaa.authorization.security.PermissionCheckResult;

@Component
public class ElevatedPermissionService {

	@Inject
	private AuthorizationService authorizationService;
	@Inject
	private BackendAuthenticationService backendAuthenticationService;

	@Authenticated(username = "elevated")
	@PreAuthorize("hasUAAPermission('Elevated Scope')")
	public String checkPermissionInsideAnnotation() {
		Assertions.assertNotNull(getExecutionEnvironment());
		PermissionCheckResult<Permission> checkPermissions = authorizationService.checkPermissions(null, "Elevated Scope");
		if (checkPermissions.isNotPassed()) {
			throw new RuntimeException("no permission");
		}
		return "";
	}

	public boolean checkPermissionJava() {
		Assertions.assertNull(getExecutionEnvironment());
		boolean permissionResult = backendAuthenticationService.executeWithBackendAuthentication("elevated", () -> {
			Assertions.assertNull(getExecutionEnvironment());
			PermissionCheckResult<Permission> checkPermissions = authorizationService.checkPermissions(null, "Elevated Scope");
			Assertions.assertNull(getExecutionEnvironment());
			return checkPermissions.isPassed();
		});
		return permissionResult;
	}

	public boolean checkPermissionAfterBackendSwapInJava() {
		return backendAuthenticationService.executeWithBackendAuthentication("elevated", () -> {
			PermissionCheckResult<Permission> checkPermissions = authorizationService.checkPermissions(null, "Elevated Scope");
			return checkPermissions.isPassed();
		});
	}

	private StandardEvaluationContext getExecutionEnvironment() {
		AuthorizationContext authorizationContext = AuthorizationContextHolder.getContext();
		StandardEvaluationContext executionEnvironment = authorizationContext.getExecutionEnvironment();
		return executionEnvironment;
	}

}
