// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.internal;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ResourceLoader;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.mgmtp.a12.uaa.authorization.AuthorizationDefinitionService;
import com.mgmtp.a12.uaa.authorization.model.AuthorizationDefinition;
import com.mgmtp.a12.uaa.authorization.model.internal.AuthorizationDefinitionAdapter;

import tools.jackson.databind.ObjectMapper;

@ExtendWith(SpringExtension.class)
public class AuthorizationDefinitionServiceTest {

	private static final List<String> AUTHORIZATION_DEFINITION_JSONS = Arrays.asList("classpath:testAuthorizationDefinition.json",
		"classpath:testAuthorizationDefinition_additional.json", "classpath:testAuthorizationDefinition_additional2.json");

	private final ObjectMapper mapper = new ObjectMapper();

	@Inject
	private ResourceLoader loader;

	@Test
	public void runSuccessful() throws IOException {
		// Expected
		List<AuthorizationDefinition> authorizationDefinitions = new ArrayList<>();
		for (String path : AUTHORIZATION_DEFINITION_JSONS) {
			authorizationDefinitions.add(mapper.readValue(loader.getResource(path).getInputStream(), AuthorizationDefinitionAdapter.class));
		}

		Assertions.assertEquals(authorizationDefinitions.get(0), InMemoryAuthorizationDefinitionDataHolder.getParent());
		Assertions.assertEquals(merge(authorizationDefinitions.get(2), authorizationDefinitions.get(1)), InMemoryAuthorizationDefinitionDataHolder.getChild());
	}

	private AuthorizationDefinition merge(AuthorizationDefinition source, AuthorizationDefinition dest) {
		dest.getPolicies().addAll(source.getPolicies());
		dest.getPropertyRights().addAll(source.getPropertyRights());
		dest.getRepositoryPolicies().addAll(source.getRepositoryPolicies());
		dest.getPermissions().addAll(source.getPermissions());
		dest.getPropertyPermissions().addAll(source.getPropertyPermissions());
		return dest;
	}

	@Configuration
	static class TestConfig {
		@Bean
		public AuthorizationDefinitionService crAuthorizationDefinitionService() {
			return new AuthorizationDefinitionService(AUTHORIZATION_DEFINITION_JSONS.get(0),
				Arrays.asList(AUTHORIZATION_DEFINITION_JSONS.get(1), AUTHORIZATION_DEFINITION_JSONS.get(2)));
		}

		@Bean
		public RuntimeAuthorizationDefinitionRepository createAuthorizationDefRepository() {
			return new RuntimeAuthorizationDefinitionRepository();
		}
	}
}
