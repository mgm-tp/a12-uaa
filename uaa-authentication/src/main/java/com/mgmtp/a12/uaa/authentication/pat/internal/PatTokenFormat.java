// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.internal;

/**
 * Wire format of a personal access token: {@code <prefix>_<tokenId>_<secret>}, where the prefix comes from
 * {@code mgmtp.a12.uaa.authentication.pat.token-prefix} and defaults to {@code uaapat}.
 */
public final class PatTokenFormat {

	/** Separator between prefix, token id and secret. */
	public static final String SEPARATOR = "_";

	private PatTokenFormat() {
	}

	/**
	 * Assembles the token string, which is handed to the caller exactly once on creation.
	 *
	 * @param prefix the configured token prefix
	 * @param tokenId identifier of the token record
	 * @param secret the clear text secret; only its BCrypt hash is persisted
	 * @return the full token string
	 */
	public static String format(String prefix, String tokenId, String secret) {
		return prefix + SEPARATOR + tokenId + SEPARATOR + secret;
	}
}
