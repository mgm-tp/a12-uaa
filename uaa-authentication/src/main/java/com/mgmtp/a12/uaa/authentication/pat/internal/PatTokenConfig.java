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
package com.mgmtp.a12.uaa.authentication.pat.internal;

import java.time.Duration;

import jakarta.inject.Inject;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;

/**
 * The two optional pieces around the personal access token storage: the caching decorator and the scheduled clean-up.
 * Each is switched on by a property of its own.
 */
@Configuration
@ConditionalOnAuthentication(AuthenticationType.PERSONAL_ACCESS_TOKEN)
public class PatTokenConfig {

	@Inject
	private AuthenticationProperties authenticationProperties;

	/**
	 * Caching decorator around whichever {@link PatTokenStore} is in play — the in-memory default or a project's own.
	 * <p>
	 * {@link Primary @Primary} because it is a second bean of the same type; its own {@code delegate} parameter still
	 * resolves to the other store, since Spring excludes self-references while autowiring by type.
	 */
	@Bean
	@Primary
	@ConditionalOnProperty(
			prefix = "mgmtp.a12.uaa.authentication.pat",
			name = "cached-token-storage",
			havingValue = "true")
	public CacheablePatTokenStore cacheablePatTokenStore(PatTokenStore delegate, CacheManager cacheManager) {
		return new CacheablePatTokenStore(delegate, cacheManager);
	}

	/**
	 * Scheduled clean-up of dead token records, absent unless the application asks for it. Scheduling itself is enabled by
	 * the {@code @EnableScheduling} of the authentication auto-configuration.
	 */
	@Bean
	@ConditionalOnProperty(
			prefix = "mgmtp.a12.uaa.authentication.pat.cleanup",
			name = "enabled",
			havingValue = "true")
	public PatTokenCleaner patTokenCleaner(PatTokenStore tokenStore) {
		Duration retention = authenticationProperties.getPat().getCleanup().getRetention();
		return new PatTokenCleaner(tokenStore, retention);
	}
}
