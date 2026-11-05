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
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.mgmtp.a12.uaa.authentication.internal.CacheStorageType;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;

/**
 * The caching annotations only take effect through a Spring proxy, so this runs the decorator inside a context — a plain
 * {@code new CacheablePatTokenStore(…)} would pass every assertion here without caching anything.
 */
class CacheablePatTokenStoreTest {

	private AnnotationConfigApplicationContext context;

	private CountingPatTokenStore delegate;

	private PatTokenStore store;

	@BeforeEach
	void setUp() {
		context = new AnnotationConfigApplicationContext(CachingTestConfig.class);
		delegate = context.getBean(CountingPatTokenStore.class);
		// by name and as the interface: the caching proxy implements PatTokenStore, it is not a subclass of the decorator
		store = context.getBean("cacheablePatTokenStore", PatTokenStore.class);
	}

	@AfterEach
	void tearDown() {
		context.close();
	}

	@Test
	void cachesFindByIdBecauseItRunsOnEveryRequest() {
		store.findById("tokenId");
		store.findById("tokenId");
		store.findById("tokenId");

		Assertions.assertEquals(1, delegate.findByIdCalls.get());
	}

	@Test
	void updateEvictsSoARevocationTakesEffectAtOnce() {
		store.findById("tokenId");
		store.update(delegate.record);

		store.findById("tokenId");

		Assertions.assertEquals(2, delegate.findByIdCalls.get());
	}

	@Test
	void storeEvictsTheEntryOfTheStoredToken() {
		store.findById("tokenId");
		store.store(delegate.record);

		store.findById("tokenId");

		Assertions.assertEquals(2, delegate.findByIdCalls.get());
	}

	@Test
	void passesFindByUsernameThrough() {
		store.findByUsername("admin");
		store.findByUsername("admin");

		Assertions.assertEquals(2, delegate.findByUsernameCalls.get());
	}

	@Test
	void forwardsTheCleanUpCutoffUnchanged() {
		Instant cutoff = Instant.parse("2026-05-02T12:00:00Z");

		Assertions.assertEquals(7, store.deleteExpired(cutoff));
		Assertions.assertEquals(cutoff, delegate.lastCutoff);
	}

	/**
	 * The cache is the application's to register, and UAA only looks it up by name. Failing in the constructor turns a
	 * missing {@code patTokenCache} into a startup error instead of a per-request cache miss nobody notices.
	 */
	@Test
	void failsFastWhenTheCacheIsNotRegistered() {
		CacheManager withoutPatCache = new ConcurrentMapCacheManager("someOtherCache");

		Assertions.assertThrows(RuntimeException.class,
				() -> new CacheablePatTokenStore(new CountingPatTokenStore(), withoutPatCache));
	}

	@Configuration
	@EnableCaching
	static class CachingTestConfig {

		@Bean
		CacheManager cacheManager() {
			return new ConcurrentMapCacheManager(CacheStorageType.PAT_TOKEN);
		}

		@Bean
		CountingPatTokenStore delegate() {
			return new CountingPatTokenStore();
		}

		@Bean
		CacheablePatTokenStore cacheablePatTokenStore(CountingPatTokenStore delegate, CacheManager cacheManager) {
			return new CacheablePatTokenStore(delegate, cacheManager);
		}
	}

	/**
	 * A hand-written delegate rather than a mock: the assertions are about how often the decorator reaches the store,
	 * which reads more directly as a counter than as a verification of an interaction through two proxies.
	 */
	static class CountingPatTokenStore implements PatTokenStore {

		private final PatTokenRecord record = new PatTokenRecord("tokenId", "$2a$10$hash", "admin", "my MCP client",
				Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-12-31T00:00:00Z"));

		private final AtomicInteger findByIdCalls = new AtomicInteger();

		private final AtomicInteger findByUsernameCalls = new AtomicInteger();

		private Instant lastCutoff;

		@Override
		public void store(PatTokenRecord record) {
			// nothing to keep — the assertions are about the cache, not about storage
		}

		@Override
		public Optional<PatTokenRecord> findById(String tokenId) {
			findByIdCalls.incrementAndGet();
			return Optional.of(record);
		}

		@Override
		public List<PatTokenRecord> findByUsername(String username) {
			findByUsernameCalls.incrementAndGet();
			return List.of(record);
		}

		@Override
		public void update(PatTokenRecord record) {
			// nothing to keep
		}

		@Override
		public int deleteExpired(Instant cutoff) {
			lastCutoff = cutoff;
			return 7;
		}
	}
}
