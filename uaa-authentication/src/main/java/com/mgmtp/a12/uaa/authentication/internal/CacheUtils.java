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
 * THIS SOFTWARE IS PROVIDED “AS IS” AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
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
