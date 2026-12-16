// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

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
