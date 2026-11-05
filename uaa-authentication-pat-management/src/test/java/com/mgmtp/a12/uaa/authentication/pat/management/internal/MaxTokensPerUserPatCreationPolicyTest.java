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
