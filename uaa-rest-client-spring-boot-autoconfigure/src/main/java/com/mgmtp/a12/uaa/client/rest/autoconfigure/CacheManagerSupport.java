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
