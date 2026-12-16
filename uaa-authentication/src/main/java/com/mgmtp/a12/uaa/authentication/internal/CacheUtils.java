// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.internal;

import java.util.Optional;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

public class CacheUtils {

	private static final String CACHE_MANAGER_MISSING_MESSAGE = "No cache manager is defined. A [org.springframework.cache.CacheManager] bean is required"
		+ " for the %s because it is enabled by the configuration property [mgmtp.a12.uaa.authentication.cached-token-storage.enabled].";

	public static void verifyCaches(CacheManager cacheManager, String cacheName) {
		Cache cache = cacheManager.getCache(cacheName);
		Optional.ofNullable(cache).orElseThrow(() -> new RuntimeException("Please define cache with name [%s].".formatted(cacheName)));
	}

	/**
	 * Returns the cache manager a cached storage or repository needs, or fails naming both the missing bean
	 * and the property that asked for the cached variant.
	 *
	 * @param cacheManager the optional cache manager bean
	 * @param purpose what needs the cache manager, for example {@code "cached JWT token storage"}
	 */
	public static CacheManager requireCacheManager(Optional<CacheManager> cacheManager, String purpose) {
		return cacheManager.orElseThrow(() -> new IllegalStateException(CACHE_MANAGER_MISSING_MESSAGE.formatted(purpose)));
	}

}
