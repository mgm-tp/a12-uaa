// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.autoconfigure;

import java.util.Optional;

import org.springframework.cache.CacheManager;

/**
 * Shared failure for the rest client configurations that need a cache manager, so that both report the
 * missing bean and the property that asked for the cache with one wording.
 */
final class CacheManagerSupport {

	private static final String CACHE_MANAGER_MISSING_MESSAGE = "Configure spring caching infrastructure please."
		+ " A [org.springframework.cache.CacheManager] bean is required because the UAA rest client cache is enabled"
		+ " by the configuration property [mgmtp.a12.uaa.authentication.client.rest.cache.enabled]";

	private CacheManagerSupport() {
	}

	static CacheManager requireCacheManager(Optional<CacheManager> cacheManager) {
		return cacheManager.orElseThrow(() -> new IllegalStateException(CACHE_MANAGER_MISSING_MESSAGE));
	}

}
