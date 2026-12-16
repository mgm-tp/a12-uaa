// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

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
