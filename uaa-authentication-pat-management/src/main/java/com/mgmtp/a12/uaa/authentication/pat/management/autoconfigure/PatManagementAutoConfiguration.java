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
