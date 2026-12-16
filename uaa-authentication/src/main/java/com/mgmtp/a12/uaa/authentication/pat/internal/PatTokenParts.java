// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.internal;

import java.util.Optional;

record PatTokenParts(String tokenId, String secret) {

	static final int EXPECTED_PARTS = 2;

	/**
	 * Splits a token string into its two parts, or answers empty when it does not carry the configured prefix. The prefix
	 * is stripped before splitting, so it may contain the separator itself.
	 */
	static Optional<PatTokenParts> parse(String rawToken, String prefix) {
		String header = prefix + PatTokenFormat.SEPARATOR;
		if (rawToken == null || !rawToken.startsWith(header)) {
			return Optional.empty();
		}
		String[] parts = rawToken.substring(header.length()).split(PatTokenFormat.SEPARATOR, EXPECTED_PARTS);
		if (parts.length != EXPECTED_PARTS || parts[0].isBlank() || parts[1].isBlank()) {
			return Optional.empty();
		}
		return Optional.of(new PatTokenParts(parts[0], parts[1]));
	}
}
