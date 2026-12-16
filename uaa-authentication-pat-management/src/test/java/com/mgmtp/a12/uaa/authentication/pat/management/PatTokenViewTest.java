// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.management;

import java.lang.reflect.RecordComponent;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;

class PatTokenViewTest {

	private static final Instant CREATED_AT = Instant.parse("2026-01-01T00:00:00Z");

	/**
	 * The view is what the REST endpoints serialize, so a field carrying the BCrypt hash would publish it to every caller
	 * of the token list. Asserting over the record components rather than over one instance is what keeps a field added
	 * later from slipping through.
	 */
	@Test
	void carriesNoSecretAtAll() {
		List<String> components = Arrays.stream(PatTokenView.class.getRecordComponents())
				.map(RecordComponent::getName)
				.toList();

		Assertions.assertEquals(
				List.of("tokenId", "name", "createdAt", "expiresAt", "revoked", "revokedAt", "lastUsedAt", "active"),
				components);
	}

	@Test
	void projectsTheMetadataOfTheRecord() {
		PatTokenRecord record = new PatTokenRecord("theTokenId", "$2a$10$hash", "admin", "my MCP client", CREATED_AT,
				CREATED_AT.plus(Duration.ofDays(30)));
		record.setLastUsedAt(CREATED_AT.plus(Duration.ofHours(1)));

		PatTokenView view = PatTokenView.from(record);

		Assertions.assertEquals("theTokenId", view.tokenId());
		Assertions.assertEquals("my MCP client", view.name());
		Assertions.assertEquals(CREATED_AT, view.createdAt());
		Assertions.assertEquals(CREATED_AT.plus(Duration.ofDays(30)), view.expiresAt());
		Assertions.assertEquals(CREATED_AT.plus(Duration.ofHours(1)), view.lastUsedAt());
		Assertions.assertFalse(view.revoked());
		Assertions.assertNull(view.revokedAt());
	}

	@Test
	void reportsAnExpiredTokenAsInactive() {
		PatTokenRecord record = new PatTokenRecord("theTokenId", "$2a$10$hash", "admin", "expired", CREATED_AT,
				Instant.now().minus(Duration.ofSeconds(1)));

		PatTokenView view = PatTokenView.from(record);

		Assertions.assertFalse(view.active());
		Assertions.assertFalse(view.revoked());
	}

	@Test
	void reportsARevokedTokenAsRevokedAndInactive() {
		PatTokenRecord record = new PatTokenRecord("theTokenId", "$2a$10$hash", "admin", "revoked", CREATED_AT,
				Instant.now().plus(Duration.ofDays(30)));
		record.setRevoked(true);
		record.setRevokedAt(CREATED_AT.plus(Duration.ofDays(2)));

		PatTokenView view = PatTokenView.from(record);

		Assertions.assertTrue(view.revoked());
		Assertions.assertFalse(view.active());
		Assertions.assertEquals(CREATED_AT.plus(Duration.ofDays(2)), view.revokedAt());
	}

	@Test
	void reportsANonExpiringTokenAsActiveWithoutExpiry() {
		PatTokenRecord record =
				new PatTokenRecord("theTokenId", "$2a$10$hash", "admin", "forever", CREATED_AT, null);

		PatTokenView view = PatTokenView.from(record);

		Assertions.assertNull(view.expiresAt());
		Assertions.assertTrue(view.active());
	}
}
