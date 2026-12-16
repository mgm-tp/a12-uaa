// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.backend;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

import com.mgmtp.a12.uaa.authorization.AuthorizationContext;
import com.mgmtp.a12.uaa.authorization.AuthorizationContextHolder;

@SpringBootTest(classes = { TestConfiguration.class })
@ActiveProfiles("no_super_user")
public class ExecutionEnvironmentTest {

	@Inject
	private WrappingService wrappingService;

	@Test
	@WithMockUser(username = "test")
	public void checkExecutionEnvironmentIsolation() throws Exception {
		Assertions.assertNull(getExecutionEnvironment());
		boolean multiplePermissions = wrappingService.executeMultipleServicesAnnotation();
		Assertions.assertNull(getExecutionEnvironment());
		Assertions.assertTrue(multiplePermissions);
	}

	@Test
	@WithMockUser(username = "test")
	public void checkExecutionCleaning() throws Exception {
		Assertions.assertNull(getExecutionEnvironment());
		boolean multiplePermissions = wrappingService.executeMultipleServicesJava();
		Assertions.assertNull(getExecutionEnvironment());
		Assertions.assertTrue(multiplePermissions);
	}

	@Test
	@WithMockUser(username = "test")
	public void checkBackendSwapInsideAnnotation() throws Exception {
		Assertions.assertNull(getExecutionEnvironment());
		boolean elevatedPassed = wrappingService.executeBackendSwapInsideAnnotation();
		Assertions.assertNull(getExecutionEnvironment());
		Assertions.assertTrue(elevatedPassed, "Elevated Scope must pass after BackendAuthenticationService swap");
	}

	private StandardEvaluationContext getExecutionEnvironment() {
		AuthorizationContext authorizationContext = AuthorizationContextHolder.getContext();
		StandardEvaluationContext executionEnvironment = authorizationContext.getExecutionEnvironment();
		return executionEnvironment;
	}

}
