// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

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
