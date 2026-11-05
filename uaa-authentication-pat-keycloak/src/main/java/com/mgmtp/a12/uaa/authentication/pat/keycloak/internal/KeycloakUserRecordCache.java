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
package com.mgmtp.a12.uaa.authentication.pat.keycloak.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserLoader;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserRecord;

/**
 * Shared username keyed cache in front of the {@link KeycloakUserLoader}, read by the authority converter, the
 * principal converter and the property extractor alike.
 * <p>
 * Optional: without a cache of the configured name every lookup goes straight to the loader, which is logged as a
 * warning once instead of failing the application. An existing cache is looked up by name in the application's
 * {@link CacheManager}, which also owns its TTL.
 */
public class KeycloakUserRecordCache {

	private static final Logger LOGGER = LoggerFactory.getLogger(KeycloakUserRecordCache.class);

	private final Cache cache;

	/**
	 * @param cacheManager the application's cache manager, or {@code null} when the application has none
	 * @param cacheName name of the cache to use
	 */
	public KeycloakUserRecordCache(CacheManager cacheManager, String cacheName) {
		this.cache = cacheManager == null ? null : cacheManager.getCache(cacheName);
		if (cache == null) {
			LOGGER.warn("No cache [{}] is defined, so every personal access token request queries the Keycloak Admin "
					+ "API. Define that cache to avoid the round-trips.", cacheName);
		}
	}

	/**
	 * @param username cache key
	 * @param loader loads the record on a cache miss, or on every call when no cache is available
	 * @return the cached or freshly loaded record
	 */
	public KeycloakUserRecord get(String username, KeycloakUserLoader loader) {
		return cache == null ? loader.load(username) : cache.get(username, () -> loader.load(username));
	}
}
