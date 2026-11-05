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
