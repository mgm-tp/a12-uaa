// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class PatTokenRecordTest {

	private static final Instant CREATED_AT = Instant.parse("2026-01-01T00:00:00Z");

	@Test
	void tokenWithoutExpiryNeverExpires() {
		PatTokenRecord record = record(null);

		Assertions.assertFalse(record.isExpired());
		Assertions.assertTrue(record.isActive());
	}

	@Test
	void expiryInTheFutureIsNotExpired() {
		PatTokenRecord record = record(Instant.now().plus(Duration.ofMinutes(1)));

		Assertions.assertFalse(record.isExpired());
		Assertions.assertTrue(record.isActive());
	}

	@Test
	void expiryInThePastIsExpiredAndInactive() {
		PatTokenRecord record = record(Instant.now().minus(Duration.ofSeconds(1)));

		Assertions.assertTrue(record.isExpired());
		Assertions.assertFalse(record.isActive());
	}

	/**
	 * The expiry instant itself still counts as alive — {@code isExpired} compares with {@code isAfter}. A token expiring
	 * "in 30 days" is therefore usable for the whole of the last second, which is the behaviour the lifetime properties
	 * promise.
	 */
	@Test
	void expiryInstantItselfIsNotYetExpired() {
		Instant expiresAt = Instant.now().plus(Duration.ofMinutes(5));
		PatTokenRecord record = record(expiresAt);

		Assertions.assertFalse(record.isExpired());
	}

	@Test
	void revokedTokenIsInactiveWhateverTheExpirySays() {
		PatTokenRecord record = record(Instant.now().plus(Duration.ofDays(30)));
		record.setRevoked(true);

		Assertions.assertFalse(record.isExpired());
		Assertions.assertFalse(record.isActive());
	}

	/**
	 * The record travels through {@code patTokenCache} when the cacheable storage tier is on, and JSR-107 caches store by
	 * value: Ehcache serializes every entry. A field that is not serializable would surface as a
	 * {@code NotSerializableException} at runtime in a project that enables the cache, never in a test that only exercises
	 * the store — hence this round trip.
	 */
	@Test
	void survivesJavaSerializationRoundTrip() throws Exception {
		PatTokenRecord record = record(CREATED_AT.plus(Duration.ofDays(30)));
		record.setRevoked(true);
		record.setRevokedAt(CREATED_AT.plus(Duration.ofDays(1)));
		record.setLastUsedAt(CREATED_AT.plus(Duration.ofHours(2)));

		PatTokenRecord copy = serializeAndBack(record);

		Assertions.assertEquals(record.getTokenId(), copy.getTokenId());
		Assertions.assertEquals(record.getSecretHash(), copy.getSecretHash());
		Assertions.assertEquals(record.getUsername(), copy.getUsername());
		Assertions.assertEquals(record.getName(), copy.getName());
		Assertions.assertEquals(record.getCreatedAt(), copy.getCreatedAt());
		Assertions.assertEquals(record.getExpiresAt(), copy.getExpiresAt());
		Assertions.assertEquals(record.isRevoked(), copy.isRevoked());
		Assertions.assertEquals(record.getRevokedAt(), copy.getRevokedAt());
		Assertions.assertEquals(record.getLastUsedAt(), copy.getLastUsedAt());
	}

	private static PatTokenRecord serializeAndBack(PatTokenRecord record) throws Exception {
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
			out.writeObject(record);
		}
		try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
			return (PatTokenRecord) in.readObject();
		}
	}

	private static PatTokenRecord record(Instant expiresAt) {
		return new PatTokenRecord("tokenId", "$2a$10$hash", "admin", "my MCP client", CREATED_AT, expiresAt);
	}
}
