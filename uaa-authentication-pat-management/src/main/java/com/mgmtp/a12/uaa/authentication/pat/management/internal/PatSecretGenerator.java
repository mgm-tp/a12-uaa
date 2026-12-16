// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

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
