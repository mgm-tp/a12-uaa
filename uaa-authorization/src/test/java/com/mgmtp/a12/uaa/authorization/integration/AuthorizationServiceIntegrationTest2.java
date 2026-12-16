// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.integration;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;

import com.mgmtp.a12.uaa.authorization.AuthorizationDefinitionRepository;
import com.mgmtp.a12.uaa.authorization.AuthorizationDefinitionService;
import com.mgmtp.a12.uaa.authorization.AuthorizationService;
import com.mgmtp.a12.uaa.authorization.internal.RuntimeAuthorizationDefinitionRepository;
import com.mgmtp.a12.uaa.authorization.model.Permission;
import com.mgmtp.a12.uaa.authorization.property.internal.PropertyRightsValidator;
import com.mgmtp.a12.uaa.authorization.property.internal.UAADataMasking;
import com.mgmtp.a12.uaa.authorization.security.DataMasking;
import com.mgmtp.a12.uaa.authorization.security.PermissionCheckResult;
import com.mgmtp.a12.uaa.authorization.security.PolicyProcessorFactory;
import com.mgmtp.a12.uaa.authorization.security.PropertyChangesChecker;
import com.mgmtp.a12.uaa.authorization.security.spel.internal.SpelPolicyProcessorFactory;

public class AuthorizationServiceIntegrationTest2 extends AbstractIntegrationTest {

	@Inject
	private AuthorizationService authorizationService;

	@Test
	public void noVariableInContext() {
		PermissionCheckResult<Permission> sucessCheck = authorizationService.checkPermissions(null, "Variable");
		Assertions.assertFalse(sucessCheck.isPassed());
	}

	@Test
	public void testVariableInContext() {
		Map<String, Object> variables = new HashMap<>();
		variables.put("testVariable", "test");

		PermissionCheckResult<Permission> sucessCheck = authorizationService.checkPermissions(null, "Variable",
			variables);
		Assertions.assertTrue(sucessCheck.isPassed());
	}

	@Test
	public void executeDataPreloadAndCheckResource() {
		PermissionCheckResult<Permission> checkPermissions = authorizationService.checkPermissions("TestValue", "Test Data Preload");
		Assertions.assertTrue(checkPermissions.isPassed());
		Assertions.assertEquals("Data Preload Permission", checkPermissions.getPassedPermissions().get(0).getName());

	}

	@Test
	public void executeDataPreloadAndCheckResourceFailing() {
		PermissionCheckResult<Permission> checkPermissions = authorizationService.checkPermissions("Bad Value", "Test Data Preload");
		Assertions.assertFalse(checkPermissions.isPassed());
	}

	@Configuration
	static class TestConfig {
		@Bean
		public AuthorizationDefinitionRepository createAuthorizationDefinitionRepository() {
			return new RuntimeAuthorizationDefinitionRepository();
		}

		@Bean
		public AuthorizationDefinitionService crAuthorizationDefinitionService() {
			return new AuthorizationDefinitionService("classpath:variableAuthorizationDefinition.json", null);
		}

		@Bean
		public UserDetailsService createUserDetailsService() {
			return new TestUserDetailsService();
		}

		@Bean
		public AuthorizationService authorizationService() {
			return new AuthorizationService();
		}

		@Bean
		public PolicyProcessorFactory spelFactory() {
			return new SpelPolicyProcessorFactory();
		}

		@Bean
		public PropertyRightsValidator createPropertyPermissionValidator() {
			return new PropertyRightsValidator();
		}

		@Bean
		public DataMasking createDataMasking() {
			return new UAADataMasking(createAuthorizationDefinitionRepository());
		}
		
		@Bean
		public PropertyChangesChecker createPropertyChangesChecker() {
			return new PropertyChangesChecker(Arrays.asList("com.mgmtp"));
		}
	}

}
