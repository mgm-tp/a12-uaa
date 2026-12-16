// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.internal;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;

/**
 * The job holds the only arithmetic of the clean-up, and a sign error in it would delete live tokens — so the cutoff it
 * hands to the store is what these tests assert.
 */
@ExtendWith(MockitoExtension.class)
class PatTokenCleanerTest {

	@Mock
	private PatTokenStore tokenStore;

	@Test
	void passesNowMinusRetentionAsCutoff() {
		Duration retention = Duration.ofDays(30);
		Instant before = Instant.now();

		new PatTokenCleaner(tokenStore, retention).cleanUpTokens();

		ArgumentCaptor<Instant> cutoff = ArgumentCaptor.forClass(Instant.class);
		Mockito.verify(tokenStore).deleteExpired(cutoff.capture());
		Assertions.assertFalse(cutoff.getValue().isBefore(before.minus(retention)),
				"cutoff must not reach further back than the retention");
		Assertions.assertFalse(cutoff.getValue().isAfter(Instant.now().minus(retention)),
				"cutoff must not be younger than the retention");
	}

	/**
	 * A retention of zero is the configuration of a deployment that keeps no dead records at all. It must delete
	 * everything already dead and nothing else, which means the cutoff is the current instant — not a moment in the
	 * future.
	 */
	@Test
	void zeroRetentionCutsOffAtTheCurrentInstant() {
		Instant before = Instant.now();

		new PatTokenCleaner(tokenStore, Duration.ZERO).cleanUpTokens();

		ArgumentCaptor<Instant> cutoff = ArgumentCaptor.forClass(Instant.class);
		Mockito.verify(tokenStore).deleteExpired(cutoff.capture());
		Assertions.assertFalse(cutoff.getValue().isBefore(before));
		Assertions.assertFalse(cutoff.getValue().isAfter(Instant.now()));
	}

	@Test
	void doesNotSwallowAStoreFailure() {
		Mockito.when(tokenStore.deleteExpired(Mockito.any())).thenThrow(new IllegalStateException("database is down"));
		PatTokenCleaner cleaner = new PatTokenCleaner(tokenStore, Duration.ofDays(30));

		Assertions.assertThrows(IllegalStateException.class, cleaner::cleanUpTokens);
	}
}
