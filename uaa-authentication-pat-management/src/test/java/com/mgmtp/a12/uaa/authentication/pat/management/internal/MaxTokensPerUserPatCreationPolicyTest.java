// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.management.internal;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationPolicyException;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationRequest;

@ExtendWith(MockitoExtension.class)
class MaxTokensPerUserPatCreationPolicyTest {

	private static final PatCreationRequest REQUEST = new PatCreationRequest("another one", 30);

	@Mock
	private PatTokenStore tokenStore;

	private AuthenticationProperties properties;

	private MaxTokensPerUserPatCreationPolicy policy;

	@BeforeEach
	void setUp() {
		properties = new AuthenticationProperties();
		properties.getPat().setMaxTokensPerUser(3);
		policy = new MaxTokensPerUserPatCreationPolicy(tokenStore, properties);
	}

	@Test
	void acceptsWhileBelowTheCap() {
		Mockito.when(tokenStore.findByUsername("admin")).thenReturn(active(2));

		Assertions.assertDoesNotThrow(() -> policy.evaluate("admin", REQUEST));
	}

	@Test
	void rejectsWhenTheCapIsReached() {
		Mockito.when(tokenStore.findByUsername("admin")).thenReturn(active(3));

		PatCreationPolicyException rejection =
				Assertions.assertThrows(PatCreationPolicyException.class, () -> policy.evaluate("admin", REQUEST));

		Assertions.assertTrue(rejection.getMessage().contains("3"));
	}

	/**
	 * The cap counts tokens that still work. A user whose tokens all expired is at no quota at all — and the clean-up job
	 * changes nothing about that answer, it only removes the rows later.
	 */
	@Test
	void doesNotCountExpiredTokens() {
		List<PatTokenRecord> tokens = new ArrayList<>(active(1));
		tokens.add(record("expired1", Instant.now().minus(Duration.ofDays(1))));
		tokens.add(record("expired2", Instant.now().minus(Duration.ofDays(2))));
		tokens.add(record("expired3", Instant.now().minus(Duration.ofDays(3))));
		Mockito.when(tokenStore.findByUsername("admin")).thenReturn(tokens);

		Assertions.assertDoesNotThrow(() -> policy.evaluate("admin", REQUEST));
	}

	/**
	 * Same for revoked records: they stay in the store for the audit trail, so counting them would let a user run out of
	 * tokens by rotating them.
	 */
	@Test
	void doesNotCountRevokedTokens() {
		List<PatTokenRecord> tokens = new ArrayList<>(active(1));
		for (int i = 0; i < 3; i++) {
			PatTokenRecord revoked = record("revoked" + i, Instant.now().plus(Duration.ofDays(30)));
			revoked.setRevoked(true);
			revoked.setRevokedAt(Instant.now());
			tokens.add(revoked);
		}
		Mockito.when(tokenStore.findByUsername("admin")).thenReturn(tokens);

		Assertions.assertDoesNotThrow(() -> policy.evaluate("admin", REQUEST));
	}

	@Test
	void countsNonExpiringTokens() {
		Mockito.when(tokenStore.findByUsername("admin"))
				.thenReturn(List.of(record("a", null), record("b", null), record("c", null)));

		Assertions.assertThrows(PatCreationPolicyException.class, () -> policy.evaluate("admin", REQUEST));
	}

	private static List<PatTokenRecord> active(int count) {
		List<PatTokenRecord> tokens = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			tokens.add(record("active" + i, Instant.now().plus(Duration.ofDays(30))));
		}
		return tokens;
	}

	private static PatTokenRecord record(String tokenId, Instant expiresAt) {
		return new PatTokenRecord(tokenId, "$2a$10$hash", "admin", "token " + tokenId,
				Instant.now().minus(Duration.ofDays(1)), expiresAt);
	}
}
