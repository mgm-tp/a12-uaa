// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.encryption.internal;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

import com.mgmtp.a12.uaa.authentication.jwt.encryption.DataEncoder;

/**
 * Compresses the input data with DEFLATE. Unlike {@link HuffmanEncoder}, which encodes single characters only, DEFLATE also
 * removes repeated content such as class names and access rights shared by several roles.
 * <p>
 * Used for the token claims by both the token generator and the token verifier when token compression is enabled.
 */
public class DeflateEncoder implements DataEncoder {

	private static final int BUFFER_SIZE = 1024;

	@Override
	public String encrypt(String data) {
		return Base64.getEncoder().encodeToString(compress(data.getBytes(StandardCharsets.UTF_8)));
	}

	@Override
	public String decrypt(String encrypted) {
		return new String(decompress(Base64.getDecoder().decode(encrypted)), StandardCharsets.UTF_8);
	}

	private static byte[] compress(byte[] input) {
		Deflater deflater = new Deflater(Deflater.BEST_COMPRESSION, true);
		try {
			deflater.setInput(input);
			deflater.finish();
			ByteArrayOutputStream output = new ByteArrayOutputStream(input.length);
			byte[] buffer = new byte[BUFFER_SIZE];
			while (!deflater.finished()) {
				output.write(buffer, 0, deflater.deflate(buffer));
			}
			return output.toByteArray();
		} finally {
			deflater.end();
		}
	}

	private static byte[] decompress(byte[] input) {
		Inflater inflater = new Inflater(true);
		try {
			inflater.setInput(input);
			ByteArrayOutputStream output = new ByteArrayOutputStream(input.length * 4);
			byte[] buffer = new byte[BUFFER_SIZE];
			while (!inflater.finished()) {
				int length = inflater.inflate(buffer);
				if (length == 0 && !inflater.finished() && (inflater.needsInput() || inflater.needsDictionary())) {
					throw new IllegalArgumentException("Unable to decompress data, the input is truncated");
				}
				output.write(buffer, 0, length);
			}
			return output.toByteArray();
		} catch (DataFormatException e) {
			throw new IllegalArgumentException("Unable to decompress data", e);
		} finally {
			inflater.end();
		}
	}

}
