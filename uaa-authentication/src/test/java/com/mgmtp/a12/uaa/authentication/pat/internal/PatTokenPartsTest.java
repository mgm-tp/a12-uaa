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
