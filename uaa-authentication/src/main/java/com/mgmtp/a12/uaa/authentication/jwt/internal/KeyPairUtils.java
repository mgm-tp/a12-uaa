// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;

public class KeyPairUtils {

	private static final String KEY_ALGORITHM = "RSA";
	private static final int KEY_SIZE_BITS = 2048;

	private static final KeyPair DEFAULT_KEY_PAIR = generateKeyPair();

	public static KeyPair getDefaultKeyPair() {
		return DEFAULT_KEY_PAIR;
	}

	private static KeyPair generateKeyPair() {
		KeyPairGenerator keyPairGenerator;
		try {
			keyPairGenerator = KeyPairGenerator.getInstance(KEY_ALGORITHM);
			keyPairGenerator.initialize(KEY_SIZE_BITS);
			return keyPairGenerator.generateKeyPair();
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("Unable to generate the default key pair for the algorithm [%s] with a key size of [%d] bit(s)"
				.formatted(KEY_ALGORITHM, KEY_SIZE_BITS), e);
		}
	}
}
