// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.internal;

import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * The parser is the first gate of the verification sequence, so everything it lets through reaches a store lookup and a
 * BCrypt comparison. These cases pin what it rejects.
 */
class PatTokenPartsTest {

	private static final String PREFIX = "uaapat";

	@Test
	void parsesTokenIdAndSecret() {
		Optional<PatTokenParts> parts = PatTokenParts.parse("uaapat_theTokenId_theSecret", PREFIX);

		Assertions.assertTrue(parts.isPresent());
		Assertions.assertEquals("theTokenId", parts.get().tokenId());
		Assertions.assertEquals("theSecret", parts.get().secret());
	}

	@Test
	void acceptsTheConfiguredPrefix() {
		Optional<PatTokenParts> parts = PatTokenParts.parse("ghp_theTokenId_theSecret", "ghp");

		Assertions.assertTrue(parts.isPresent());
		Assertions.assertEquals("theTokenId", parts.get().tokenId());
	}

	/** The prefix is stripped before splitting, so a configured prefix may carry the separator itself. */
	@Test
	void acceptsAPrefixContainingTheSeparator() {
		Optional<PatTokenParts> parts = PatTokenParts.parse("acme_pat_theTokenId_theSecret", "acme_pat");

		Assertions.assertTrue(parts.isPresent());
		Assertions.assertEquals("theTokenId", parts.get().tokenId());
		Assertions.assertEquals("theSecret", parts.get().secret());
	}

	/** Splitting with a limit keeps a secret intact that carries the separator itself. */
	@Test
	void keepsSeparatorsInsideTheSecret() {
		Optional<PatTokenParts> parts = PatTokenParts.parse("uaapat_theTokenId_secret_with_separators", PREFIX);

		Assertions.assertTrue(parts.isPresent());
		Assertions.assertEquals("theTokenId", parts.get().tokenId());
		Assertions.assertEquals("secret_with_separators", parts.get().secret());
	}

	@Test
	void rejectsNullToken() {
		Assertions.assertTrue(PatTokenParts.parse(null, PREFIX).isEmpty());
	}

	@Test
	void rejectsForeignPrefix() {
		Assertions.assertTrue(PatTokenParts.parse("ghp_theTokenId_theSecret", PREFIX).isEmpty());
		Assertions.assertTrue(PatTokenParts.parse("UAAPAT_theTokenId_theSecret", PREFIX).isEmpty());
	}

	@Test
	void rejectsMissingSecret() {
		Assertions.assertTrue(PatTokenParts.parse("uaapat_theTokenId", PREFIX).isEmpty());
	}

	@Test
	void rejectsBlankParts() {
		Assertions.assertTrue(PatTokenParts.parse("uaapat__theSecret", PREFIX).isEmpty());
		Assertions.assertTrue(PatTokenParts.parse("uaapat_theTokenId_", PREFIX).isEmpty());
		Assertions.assertTrue(PatTokenParts.parse("uaapat_theTokenId_   ", PREFIX).isEmpty());
	}

	@Test
	void rejectsPrefixOnly() {
		Assertions.assertTrue(PatTokenParts.parse("uaapat_", PREFIX).isEmpty());
	}
}
