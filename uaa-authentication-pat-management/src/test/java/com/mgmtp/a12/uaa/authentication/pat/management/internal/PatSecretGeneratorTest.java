// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.management.internal;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class PatSecretGeneratorTest {

	private final PatSecretGenerator generator = new PatSecretGenerator();

	/**
	 * The lengths carry the entropy the design promises — 22 Base62 characters for 128 bits of token id, 43 for 256 bits
	 * of secret. Shortening either weakens the token without any other symptom.
	 */
	@Test
	void generatesTheDocumentedLengths() {
		Assertions.assertEquals(PatSecretGenerator.TOKEN_ID_LENGTH, generator.generateTokenId().length());
		Assertions.assertEquals(PatSecretGenerator.SECRET_LENGTH, generator.generateSecret().length());
	}

	/**
	 * Base62 keeps both parts safe in URLs, headers and database keys — and the token format uses {@code _} as separator,
	 * so a character outside this alphabet could break parsing.
	 */
	@Test
	void generatesBase62Only() {
		for (int i = 0; i < 200; i++) {
			Assertions.assertTrue(generator.generateTokenId().matches("[0-9A-Za-z]+"));
			Assertions.assertTrue(generator.generateSecret().matches("[0-9A-Za-z]+"));
		}
	}

	@Test
	void generatesDistinctValues() {
		Set<String> tokenIds = new HashSet<>();
		Set<String> secrets = new HashSet<>();
		for (int i = 0; i < 500; i++) {
			tokenIds.add(generator.generateTokenId());
			secrets.add(generator.generateSecret());
		}

		Assertions.assertEquals(500, tokenIds.size());
		Assertions.assertEquals(500, secrets.size());
	}
}
