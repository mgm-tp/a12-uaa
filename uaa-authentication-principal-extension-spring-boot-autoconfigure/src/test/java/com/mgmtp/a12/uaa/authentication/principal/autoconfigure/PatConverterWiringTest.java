/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED "AS IS" AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
package com.mgmtp.a12.uaa.authentication.principal.autoconfigure;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;

import com.mgmtp.a12.uaa.authentication.pat.PatConverter;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.autoconfigure.KeycloakPatAutoConfiguration;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.internal.KeycloakPatPrincipalConverter;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalFactory;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalProcessor;
import com.mgmtp.a12.uaa.authentication.principal.PropertyExtractor;
import com.mgmtp.a12.uaa.authentication.principal.a12internal.RoleMappingProcessor;
import com.mgmtp.a12.uaa.authentication.principal.internal.PrincipalDataProcessor;
import com.mgmtp.a12.uaa.authentication.principal.pat.internal.PatPrincipalConverter;

/**
 * Two artifacts contribute a {@link PatConverter} and both declare it {@code @ConditionalOnMissingBean}, so which one
 * ends up injected was decided by auto-configuration order until {@code ignored} and {@code @Primary} took that decision
 * away. The wiring produced no error either way — the wrong converter simply meant a disabled Keycloak user kept
 * authenticating. These assertions are what turns that back into a failing build.
 */
class PatConverterWiringTest {

	/**
	 * The URL is what activates the artifact; the realm and the credentials are what the admin client refuses to be built
	 * without. No client secret — the built-in {@code admin-cli} client needs none.
	 */
	private static final String[] KEYCLOAK_CONFIGURED = {
			"mgmtp.a12.uaa.authentication.pat.keycloak.auth-server-url=http://localhost:9090",
			"mgmtp.a12.uaa.authentication.pat.keycloak.realm=UAARealm",
			"mgmtp.a12.uaa.authentication.pat.keycloak.username=pat-reader",
			"mgmtp.a12.uaa.authentication.pat.keycloak.password=pat-reader" };

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
			.withUserConfiguration(SupportConfig.class)
			.withPropertyValues("mgmtp.a12.uaa.authentication.types=PERSONAL_ACCESS_TOKEN");

	@Test
	void theDefaultConverterIsTheOnlyOneWithoutTheKeycloakArtifactConfigured() {
		runner.withConfiguration(AutoConfigurations.of(PatAutoConfiguration.class)).run(context -> {
			Assertions.assertEquals(1, context.getBeansOfType(PatConverter.class).size());
			Assertions.assertEquals(PatPrincipalConverter.class, context.getBean(PatConverter.class).getClass());
		});
	}

	/**
	 * Asserts the <em>injected</em> converter, not merely that the Keycloak bean exists. With the Keycloak configuration
	 * evaluated first the default one backs off on its own {@code @ConditionalOnMissingBean}, so a single bean remains;
	 * were the order reversed, both would exist and {@code @Primary} would decide. Either way the provider must end up with
	 * the Keycloak converter, which is what {@code getBean} answers here.
	 */
	@Test
	void theKeycloakConverterIsTheInjectedOneWhenTheRealmIsConfigured() {
		runner.withConfiguration(AutoConfigurations.of(PatAutoConfiguration.class, KeycloakPatAutoConfiguration.class))
				.withPropertyValues(KEYCLOAK_CONFIGURED)
				.run(context -> {
					Assertions.assertInstanceOf(KeycloakPatPrincipalConverter.class,
							context.getBean(PatConverter.class));
					Assertions.assertEquals(1, context.getBeansOfType(KeycloakPatPrincipalConverter.class).size());
				});
	}

	/**
	 * The same in the other registration order. {@code @AutoConfigureBefore} alone would leave this to the sorter — and
	 * the sorter reads the annotation from a class file, which is exactly the kind of detail that broke silently before.
	 */
	@Test
	void theKeycloakConverterAlsoWinsInTheOppositeRegistrationOrder() {
		runner.withConfiguration(AutoConfigurations.of(KeycloakPatAutoConfiguration.class, PatAutoConfiguration.class))
				.withPropertyValues(KEYCLOAK_CONFIGURED)
				.run(context -> Assertions.assertInstanceOf(KeycloakPatPrincipalConverter.class,
						context.getBean(PatConverter.class)));
	}

	/**
	 * A converter the project defines is not a {@code PatPrincipalConverter}, so it is not among the ignored types: the
	 * Keycloak bean backs off and the project keeps full control of principal construction.
	 */
	@Test
	void aProjectConverterReplacesBoth() {
		runner.withConfiguration(AutoConfigurations.of(PatAutoConfiguration.class, KeycloakPatAutoConfiguration.class))
				.withPropertyValues(KEYCLOAK_CONFIGURED)
				.withUserConfiguration(ProjectConverterConfig.class)
				.run(context -> {
					Assertions.assertEquals(1, context.getBeansOfType(PatConverter.class).size());
					Assertions.assertTrue(context.getBeansOfType(KeycloakPatPrincipalConverter.class).isEmpty());
					Assertions.assertTrue(context.getBeansOfType(PatPrincipalConverter.class).isEmpty());
				});
	}

	/**
	 * Being on the classpath is not enough. Without the server URL the artifact stays dormant — otherwise an application
	 * that ships it but resolves principals from its own store would build an admin client without a server and register a
	 * second {@link PropertyExtractor} next to its own.
	 */
	@Test
	void theKeycloakArtifactStaysDormantWithoutAServerUrl() {
		runner.withConfiguration(AutoConfigurations.of(PatAutoConfiguration.class, KeycloakPatAutoConfiguration.class))
				.run(context -> {
					Assertions.assertEquals(PatPrincipalConverter.class, context.getBean(PatConverter.class).getClass());
					Assertions.assertTrue(context.getBeansOfType(PropertyExtractor.class).isEmpty());
				});
	}

	@Test
	void nothingIsContributedWithoutThePatAuthenticationType() {
		new ApplicationContextRunner()
				.withUserConfiguration(SupportConfig.class)
				.withConfiguration(
						AutoConfigurations.of(PatAutoConfiguration.class, KeycloakPatAutoConfiguration.class))
				.withPropertyValues("mgmtp.a12.uaa.authentication.types=LOCAL")
				.run(context -> Assertions.assertTrue(context.getBeansOfType(PatConverter.class).isEmpty()));
	}

	@Configuration
	static class SupportConfig {

		/**
		 * The real {@link PrincipalProcessor} with mocked collaborators, because Spring injects its {@code @Inject} fields
		 * whether the bean comes from a factory method or from scanning. The principal pipeline itself is tested in
		 * {@code uaa-authentication-principal-extension}; here it is only the collaborator both converters need.
		 */
		@Bean
		PrincipalProcessor principalProcessor() {
			return new PrincipalProcessor();
		}

		@Bean
		RoleMappingProcessor roleMappingProcessor() {
			return Mockito.mock(RoleMappingProcessor.class);
		}

		@Bean
		PrincipalFactory principalFactory() {
			return Mockito.mock(PrincipalFactory.class);
		}

		@Bean
		PrincipalDataProcessor principalDataProcessor() {
			return Mockito.mock(PrincipalDataProcessor.class);
		}
	}

	@Configuration
	static class ProjectConverterConfig {

		@Bean
		PatConverter projectPatConverter() {
			return record -> new User(record.getUsername(), "", List.of());
		}
	}
}
