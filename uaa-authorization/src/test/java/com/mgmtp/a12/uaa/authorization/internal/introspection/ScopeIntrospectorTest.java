// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.internal.introspection;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ResourceLoader;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.mgmtp.a12.uaa.authorization.AuthorizationDefinitionService;
import com.mgmtp.a12.uaa.authorization.internal.RuntimeAuthorizationDefinitionRepository;

import tools.jackson.databind.ObjectMapper;

@ExtendWith(SpringExtension.class)
public class ScopeIntrospectorTest {

	private static final List<String> AUTHORIZATION_DEFINITION_JSONS =
		Arrays.asList("classpath:testAuthorizationDefinition.json", "classpath:testAuthorizationDefinition_additional.json");

	private final ObjectMapper mapper = new ObjectMapper();

	private Environment environment;

	@Inject
	private ResourceLoader loader;

	@Inject
	private RuntimeAuthorizationDefinitionRepository authorizationDefRepository;

	@BeforeEach
	void beforeEach() {
		this.environment = Mockito.mock(Environment.class);
	}

	@Test
	void testIntrospect_EmptyRules() {
		RuntimeAuthorizationDefinitionRepository mockRepo = Mockito.mock(RuntimeAuthorizationDefinitionRepository.class);
		Mockito.when(mockRepo.getPermissions()).thenReturn(new HashSet<>());
		boolean result =
			AuthorizationIntrospectorFactory.getInstance(mockRepo, environment)
				.getScopeIntrospector()
				.process();

		Assertions.assertTrue(result);
	}

	@Test
	void testIntrospect_orphanScopes() {
		Mockito.when(environment.getProperty(Mockito.anyString())).thenReturn("url::inline policies success");
		boolean result =
			AuthorizationIntrospectorFactory.getInstance(authorizationDefRepository, environment)
				.getScopeIntrospector()
				.process();

		Assertions.assertFalse(result);
	}

	@Configuration
	static class TestConfig {
		@Bean
		public AuthorizationDefinitionService crAuthorizationDefinitionService() {
			return new AuthorizationDefinitionService(AUTHORIZATION_DEFINITION_JSONS.get(0),
				List.of(AUTHORIZATION_DEFINITION_JSONS.get(1)));
		}

		@Bean
		public RuntimeAuthorizationDefinitionRepository createAuthorizationDefRepository() {
			return new RuntimeAuthorizationDefinitionRepository();
		}
	}
}
