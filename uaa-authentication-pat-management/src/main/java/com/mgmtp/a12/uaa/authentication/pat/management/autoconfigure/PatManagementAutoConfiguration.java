// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.management.autoconfigure;

import java.util.List;
import java.util.Optional;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationPolicy;
import com.mgmtp.a12.uaa.authentication.pat.management.PatForeignRevocationPolicy;
import com.mgmtp.a12.uaa.authentication.pat.management.PatManagementService;
import com.mgmtp.a12.uaa.authentication.pat.management.internal.MaxLifetimePatCreationPolicy;
import com.mgmtp.a12.uaa.authentication.pat.management.internal.MaxTokensPerUserPatCreationPolicy;
import com.mgmtp.a12.uaa.authentication.pat.management.internal.PatManagementServiceImpl;
import com.mgmtp.a12.uaa.authentication.pat.management.internal.PatSecretGenerator;
import com.mgmtp.a12.uaa.authentication.pat.management.internal.TokenNamePatCreationPolicy;

/**
 * Wires the token lifecycle side of PAT: the management service, the built-in creation policies and the self-service
 * endpoints. The {@link PasswordEncoder} and the {@link PatTokenStore} come from the core PAT auto-configuration.
 */
@Configuration
@ConditionalOnAuthentication(AuthenticationType.PERSONAL_ACCESS_TOKEN)
public class PatManagementAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean(PatSecretGenerator.class)
	public PatSecretGenerator patSecretGenerator() {
		return new PatSecretGenerator();
	}

	@Bean
	public PatCreationPolicy maxLifetimePatCreationPolicy(AuthenticationProperties authenticationProperties) {
		return new MaxLifetimePatCreationPolicy(authenticationProperties);
	}

	@Bean
	public PatCreationPolicy tokenNamePatCreationPolicy() {
		return new TokenNamePatCreationPolicy();
	}

	@Bean
	public PatCreationPolicy maxTokensPerUserPatCreationPolicy(PatTokenStore tokenStore,
			AuthenticationProperties authenticationProperties) {
		return new MaxTokensPerUserPatCreationPolicy(tokenStore, authenticationProperties);
	}

	/**
	 * The {@link PatForeignRevocationPolicy} is optional: without such a bean the service denies every attempt to revoke a
	 * token of another user.
	 */
	@Bean
	@ConditionalOnMissingBean(PatManagementService.class)
	public PatManagementService patManagementService(PatTokenStore tokenStore, PasswordEncoder passwordEncoder,
			PatSecretGenerator secretGenerator, List<PatCreationPolicy> creationPolicies,
			AuthenticationProperties authenticationProperties,
			Optional<PatForeignRevocationPolicy> foreignRevocationPolicy) {
		return new PatManagementServiceImpl(tokenStore, passwordEncoder, secretGenerator, creationPolicies,
				authenticationProperties, foreignRevocationPolicy);
	}
}
