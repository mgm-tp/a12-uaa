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

import java.security.SecureRandom;

/**
 * Generates the two random parts of a personal access token from a {@link SecureRandom}. Both are Base62
 * ({@code 0-9A-Za-z}); the lengths carry at least 128 bits for the token id and 256 bits for the secret.
 */
public class PatSecretGenerator {

	private static final char[] ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".toCharArray();

	/** 22 Base62 characters ≥ 128 bits. */
	static final int TOKEN_ID_LENGTH = 22;

	/** 43 Base62 characters ≥ 256 bits. */
	static final int SECRET_LENGTH = 43;

	private final SecureRandom secureRandom = new SecureRandom();

	public String generateTokenId() {
		return randomString(TOKEN_ID_LENGTH);
	}

	/** Returns a fresh clear text secret; only its hash is persisted. */
	public String generateSecret() {
		return randomString(SECRET_LENGTH);
	}

	private String randomString(int length) {
		StringBuilder builder = new StringBuilder(length);
		for (int i = 0; i < length; i++) {
			builder.append(ALPHABET[secureRandom.nextInt(ALPHABET.length)]);
		}
		return builder.toString();
	}
}
