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
package com.mgmtp.a12.uaa.example.authentication.pat;

import java.util.concurrent.TimeUnit;

import javax.cache.CacheManager;
import javax.cache.configuration.MutableConfiguration;
import javax.cache.expiry.CreatedExpiryPolicy;
import javax.cache.expiry.Duration;

import org.springframework.boot.cache.autoconfigure.JCacheManagerCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Lifetimes of the two caches the PAT profiles use. UAA registers no TTL for either — how long a cached decision may be
 * stale is a deployment decision, and the caches Spring Boot creates from {@code spring.cache.cache-names} are eternal
 * by default.
 * <p>
 * A {@link JCacheManagerCustomizer} runs after those caches exist, so changing their configuration means destroying and
 * re-creating them. That is safe while the cache manager is still being built.
 */
@Configuration
@Profile("pat")
public class PatCacheConfiguration {

	/**
	 * The names UAA looks the caches up by: {@code patTokenCache} is fixed, {@code keycloakUserRecordCache} is what
	 * {@code pat.keycloak.user-record-cache-name} points at. Both also have to be listed in
	 * {@code spring.cache.cache-names}.
	 */
	private static final String PAT_TOKEN_CACHE = "patTokenCache";

	private static final String KEYCLOAK_USER_RECORD_CACHE = "keycloakUserRecordCache";

	/** Short on purpose: it is the window in which a role change in Keycloak is not yet effective. */
	private static final long KEYCLOAK_USER_RECORD_TTL_SECONDS = 30;

	/**
	 * The cross-instance revocation delay: a revocation evicts the entry on the instance that performed it, every other
	 * instance answers from its own cache until the entry expires.
	 */
	private static final long PAT_TOKEN_TTL_SECONDS = 30;

	@Bean
	public JCacheManagerCustomizer patCacheExpiryCustomizer() {
		return cacheManager -> {
			withTimeToLive(cacheManager, PAT_TOKEN_CACHE, PAT_TOKEN_TTL_SECONDS);
			withTimeToLive(cacheManager, KEYCLOAK_USER_RECORD_CACHE, KEYCLOAK_USER_RECORD_TTL_SECONDS);
		};
	}

	/**
	 * Replaces a cache with one that expires its entries a given time after they were written.
	 * {@link CreatedExpiryPolicy} rather than an access-based one, so a token used every second still leaves the cache.
	 */
	private static void withTimeToLive(CacheManager cacheManager, String cacheName, long seconds) {
		cacheManager.destroyCache(cacheName);
		MutableConfiguration<Object, Object> configuration = new MutableConfiguration<>()
			.setTypes(Object.class, Object.class)
			.setStoreByValue(true)
			.setExpiryPolicyFactory(CreatedExpiryPolicy.factoryOf(new Duration(TimeUnit.SECONDS, seconds)));
		cacheManager.createCache(cacheName, configuration);
	}
}
