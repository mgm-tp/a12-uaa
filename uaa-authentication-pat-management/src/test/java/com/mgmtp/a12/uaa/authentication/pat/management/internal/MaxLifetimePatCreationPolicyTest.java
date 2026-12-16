// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.management.internal;

import java.time.Duration;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationPolicyException;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationRequest;

class MaxLifetimePatCreationPolicyTest {

	private AuthenticationProperties properties;

	private MaxLifetimePatCreationPolicy policy;

	@BeforeEach
	void setUp() {
		properties = new AuthenticationProperties();
		properties.getPat().setMaxLifetime(Duration.ofDays(90));
		policy = new MaxLifetimePatCreationPolicy(properties);
	}

	@Test
	void acceptsALifetimeWithinTheMaximum() {
		Assertions.assertDoesNotThrow(() -> policy.evaluate("admin", new PatCreationRequest("ci runner", 90)));
		Assertions.assertDoesNotThrow(() -> policy.evaluate("admin", new PatCreationRequest("ci runner", 1)));
	}

	@Test
	void rejectsALifetimeBeyondTheMaximum() {
		PatCreationPolicyException rejection = Assertions.assertThrows(PatCreationPolicyException.class,
				() -> policy.evaluate("admin", new PatCreationRequest("too long", 91)));

		Assertions.assertTrue(rejection.getMessage().contains("91"));
		Assertions.assertTrue(rejection.getMessage().contains("90"));
	}

	@Test
	void rejectsALifetimeBelowOneDay() {
		Assertions.assertThrows(PatCreationPolicyException.class,
				() -> policy.evaluate("admin", new PatCreationRequest("today only", 0)));
		Assertions.assertThrows(PatCreationPolicyException.class,
				() -> policy.evaluate("admin", new PatCreationRequest("yesterday", -1)));
	}

	/**
	 * A request that is still non-expiring when the chain runs is one {@code allow-non-expiring} explicitly permits — the
	 * service resolved the default lifetime before the policies, so there is nothing left to reject here.
	 */
	@Test
	void acceptsANonExpiringRequest() {
		Assertions.assertDoesNotThrow(() -> policy.evaluate("admin", new PatCreationRequest("forever", null)));
	}
}
