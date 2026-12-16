// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.encryption.internal;

import java.util.Base64;

import com.mgmtp.a12.uaa.authentication.jwt.encryption.DataEncoder;

/**
 * Compresses the input data with Huffman coding.
 *
 * @deprecated Used only by the deprecated property {@code mgmtp.a12.uaa.authentication.jwt.compress-user.enabled}. Use
 * {@code mgmtp.a12.uaa.authentication.jwt.token-compression.enabled} instead, which compresses much better with
 * {@link DeflateEncoder}. Will be removed together with the property in the next major release.
 */
@Deprecated(since = "10.1.2", forRemoval = true)
public class HuffmanEncoder implements DataEncoder {

	@Override
	public String encrypt(String data) {
		return Base64.getEncoder().encodeToString(BetterHuffman.compress(data));
	}

	@Override
	public String decrypt(String encrypted) {
		return BetterHuffman.expand(Base64.getDecoder().decode(encrypted));
	}

}
