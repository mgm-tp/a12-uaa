// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.management.internal;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationPolicyException;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationRequest;

class TokenNamePatCreationPolicyTest {

	private final TokenNamePatCreationPolicy policy = new TokenNamePatCreationPolicy();

	@Test
	void acceptsAName() {
		Assertions.assertDoesNotThrow(() -> policy.evaluate("admin", new PatCreationRequest("ci runner", 30)));
	}

	@Test
	void rejectsAMissingName() {
		Assertions.assertThrows(PatCreationPolicyException.class,
				() -> policy.evaluate("admin", new PatCreationRequest(null, 30)));
	}

	@Test
	void rejectsABlankName() {
		Assertions.assertThrows(PatCreationPolicyException.class,
				() -> policy.evaluate("admin", new PatCreationRequest("", 30)));
		Assertions.assertThrows(PatCreationPolicyException.class,
				() -> policy.evaluate("admin", new PatCreationRequest("   ", 30)));
	}

	@Test
	void acceptsANameOfTheMaximumLength() {
		String name = "n".repeat(TokenNamePatCreationPolicy.MAX_NAME_LENGTH);

		Assertions.assertDoesNotThrow(() -> policy.evaluate("admin", new PatCreationRequest(name, 30)));
	}

	@Test
	void rejectsANameBeyondTheMaximumLength() {
		String name = "n".repeat(TokenNamePatCreationPolicy.MAX_NAME_LENGTH + 1);

		PatCreationPolicyException rejection = Assertions.assertThrows(PatCreationPolicyException.class,
				() -> policy.evaluate("admin", new PatCreationRequest(name, 30)));

		Assertions.assertTrue(rejection.getMessage().contains(String.valueOf(TokenNamePatCreationPolicy.MAX_NAME_LENGTH)));
	}
}
