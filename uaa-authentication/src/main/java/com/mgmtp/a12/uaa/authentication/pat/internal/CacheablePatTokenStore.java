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

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;

import com.mgmtp.a12.uaa.authentication.internal.CacheStorageType;
import com.mgmtp.a12.uaa.authentication.internal.CacheUtils;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;

/**
 * Caching decorator for a {@link PatTokenStore}, applied when
 * {@code mgmtp.a12.uaa.authentication.pat.cached-token-storage=true}.
 * <p>
 * Only {@link #findById(String)} is cached — the lookup of the verification path; {@link #store(PatTokenRecord)} and
 * {@link #update(PatTokenRecord)} evict the entry so a revocation takes effect immediately. The application must
 * register a cache named {@code patTokenCache} and owns its TTL; the constructor fails fast if it is missing.
 */
public class CacheablePatTokenStore implements PatTokenStore {

	private final PatTokenStore delegate;

	public CacheablePatTokenStore(PatTokenStore delegate, CacheManager cacheManager) {
		this.delegate = delegate;
		CacheUtils.verifyCaches(cacheManager, CacheStorageType.PAT_TOKEN);
	}

	@Override
	@CacheEvict(cacheNames = CacheStorageType.PAT_TOKEN, key = "#record.tokenId")
	public void store(PatTokenRecord record) {
		delegate.store(record);
	}

	@Override
	@Cacheable(cacheNames = CacheStorageType.PAT_TOKEN, key = "#tokenId")
	public Optional<PatTokenRecord> findById(String tokenId) {
		return delegate.findById(tokenId);
	}

	@Override
	public List<PatTokenRecord> findByUsername(String username) {
		return delegate.findByUsername(username);
	}

	@Override
	@CacheEvict(cacheNames = CacheStorageType.PAT_TOKEN, key = "#record.tokenId")
	public void update(PatTokenRecord record) {
		delegate.update(record);
	}

	@Override
	public int deleteExpired(Instant cutoff) {
		return delegate.deleteExpired(cutoff);
	}
}
