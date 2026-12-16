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

@Component
public class WrappingService {

	@Inject
	private ElevatedPermissionService elevatedPermissionService;
	@Inject
	private RegularService regularService;

	@PreAuthorize("hasUAAPermission('Outer Scope')")
	public boolean executeMultipleServicesAnnotation() {
		Assertions.assertNotNull(getExecutionEnvironment());
		boolean firstCall = regularService.executePermissionCheckInJava();
		Assertions.assertNotNull(getExecutionEnvironment());
		elevatedPermissionService.checkPermissionInsideAnnotation();
		Assertions.assertNotNull(getExecutionEnvironment());
		boolean secondCall = regularService.executePermissionCheckInJava();
		Assertions.assertNotNull(getExecutionEnvironment());
		return (firstCall && secondCall);
	}

	@PreAuthorize("hasUAAPermission('Outer Scope')")
	public boolean executeBackendSwapInsideAnnotation() {
		Assertions.assertNotNull(getExecutionEnvironment());
		boolean elevatedResult = elevatedPermissionService.checkPermissionAfterBackendSwapInJava();
		Assertions.assertNotNull(getExecutionEnvironment());
		return elevatedResult;
	}

	public boolean executeMultipleServicesJava() {
		Assertions.assertNull(getExecutionEnvironment());
		boolean firstCall = regularService.executePermissionCheckInJava();
		Assertions.assertNull(getExecutionEnvironment());
		boolean elevatedPermission = elevatedPermissionService.checkPermissionJava();
		Assertions.assertNull(getExecutionEnvironment());
		boolean secondCall = regularService.executePermissionCheckInJava();
		Assertions.assertNull(getExecutionEnvironment());
		return (firstCall && secondCall && elevatedPermission);
	}

	private StandardEvaluationContext getExecutionEnvironment() {
		AuthorizationContext authorizationContext = AuthorizationContextHolder.getContext();
		StandardEvaluationContext executionEnvironment = authorizationContext.getExecutionEnvironment();
		return executionEnvironment;
	}

}
