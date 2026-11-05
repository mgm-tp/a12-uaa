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

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;

class SimplePatTokenStoreTest {

	private static final Instant NOW = Instant.parse("2026-06-01T12:00:00Z");

	/** What {@code PatTokenCleaner} would pass with the default retention of 30 days. */
	private static final Instant CUTOFF = NOW.minus(Duration.ofDays(30));

	private SimplePatTokenStore store;

	@BeforeEach
	void setUp() {
		store = new SimplePatTokenStore();
	}

	@Test
	void storesAndFindsById() {
		store.store(record("a", "admin", NOW.plus(Duration.ofDays(1))));

		Optional<PatTokenRecord> found = store.findById("a");

		Assertions.assertTrue(found.isPresent());
		Assertions.assertEquals("admin", found.get().getUsername());
		Assertions.assertTrue(store.findById("unknown").isEmpty());
	}

	@Test
	void findsByUsernameOnly() {
		store.store(record("a", "admin", null));
		store.store(record("b", "admin", null));
		store.store(record("c", "reviewer", null));

		List<PatTokenRecord> tokens = store.findByUsername("admin");

		Assertions.assertEquals(2, tokens.size());
		Assertions.assertTrue(tokens.stream().allMatch(r -> "admin".equals(r.getUsername())));
		Assertions.assertTrue(store.findByUsername("nobody").isEmpty());
	}

	@Test
	void updateReplacesTheStoredRecord() {
		PatTokenRecord record = record("a", "admin", null);
		store.store(record);

		record.setName("renamed");
		record.setLastUsedAt(NOW);
		store.update(record);

		Assertions.assertEquals("renamed", store.findById("a").orElseThrow().getName());
		Assertions.assertEquals(NOW, store.findById("a").orElseThrow().getLastUsedAt());
	}

	@Test
	void deletesRecordsExpiredBeforeTheCutoff() {
		store.store(record("dead", "admin", CUTOFF.minus(Duration.ofSeconds(1))));

		Assertions.assertEquals(1, store.deleteExpired(CUTOFF));
		Assertions.assertTrue(store.findById("dead").isEmpty());
	}

	/**
	 * The point of the retention: a token that expired yesterday is gone for authentication but still listed for its
	 * owner, which is where they read why their client stopped working.
	 */
	@Test
	void keepsRecordsThatExpiredAfterTheCutoff() {
		store.store(record("recentlyExpired", "admin", CUTOFF.plus(Duration.ofDays(1))));

		Assertions.assertEquals(0, store.deleteExpired(CUTOFF));
		Assertions.assertTrue(store.findById("recentlyExpired").isPresent());
	}

	@Test
	void deletesRevokedRecordsByTheirRevokedAt() {
		PatTokenRecord longRevoked = record("longRevoked", "admin", NOW.plus(Duration.ofDays(60)));
		longRevoked.setRevoked(true);
		longRevoked.setRevokedAt(CUTOFF.minus(Duration.ofSeconds(1)));
		PatTokenRecord justRevoked = record("justRevoked", "admin", NOW.plus(Duration.ofDays(60)));
		justRevoked.setRevoked(true);
		justRevoked.setRevokedAt(CUTOFF.plus(Duration.ofDays(1)));
		store.store(longRevoked);
		store.store(justRevoked);

		Assertions.assertEquals(1, store.deleteExpired(CUTOFF));
		Assertions.assertTrue(store.findById("longRevoked").isEmpty());
		Assertions.assertTrue(store.findById("justRevoked").isPresent());
	}

	@Test
	void keepsNonExpiringRecords() {
		store.store(record("nonExpiring", "admin", null));

		Assertions.assertEquals(0, store.deleteExpired(CUTOFF));
		Assertions.assertTrue(store.findById("nonExpiring").isPresent());
	}

	/**
	 * Guards the reason {@code createdAt} is no substitute for a death timestamp: a long-lived token is created far
	 * before it dies, so ageing records by their creation would delete tokens that still authenticate.
	 */
	@Test
	void keepsActiveRecordCreatedBeforeTheCutoff() {
		store.store(new PatTokenRecord("old", "$2a$10$hash", "admin", "ci runner",
				CUTOFF.minus(Duration.ofDays(300)), NOW.plus(Duration.ofDays(30))));

		Assertions.assertEquals(0, store.deleteExpired(CUTOFF));
		Assertions.assertTrue(store.findById("old").isPresent());
	}

	@Test
	void keepsRevokedRecordWithoutRevokedAt() {
		PatTokenRecord record = record("noRevokedAt", "admin", NOW.plus(Duration.ofDays(60)));
		record.setRevoked(true);
		store.store(record);

		Assertions.assertEquals(0, store.deleteExpired(CUTOFF));
		Assertions.assertTrue(store.findById("noRevokedAt").isPresent());
	}

	@Test
	void reportsTheNumberOfDeletedRecords() {
		store.store(record("dead1", "admin", CUTOFF.minus(Duration.ofDays(1))));
		store.store(record("dead2", "reviewer", CUTOFF.minus(Duration.ofDays(2))));
		store.store(record("alive", "admin", NOW.plus(Duration.ofDays(1))));

		Assertions.assertEquals(2, store.deleteExpired(CUTOFF));
		Assertions.assertEquals(0, store.deleteExpired(CUTOFF));
		Assertions.assertTrue(store.findById("alive").isPresent());
	}

	private static PatTokenRecord record(String tokenId, String username, Instant expiresAt) {
		return new PatTokenRecord(tokenId, "$2a$10$hash", username, "token " + tokenId,
				NOW.minus(Duration.ofDays(90)), expiresAt);
	}
}
