// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.log.internal;

/**
 * Masks tokens and secrets before they are written to logs, exception messages or {@code toString()} output.
 * <p>
 * Only the last characters of a value are kept, so log lines that belong to the same token can be correlated
 * without disclosing a usable credential. Values that are too short to hide most of their content are fully masked.
 */
public final class SensitiveValues {

	public static final int TOKEN_VISIBLE_CHARS = 8;

	public static final int SECRET_VISIBLE_CHARS = 4;

	/** A value is only partially revealed when it is at least this many times longer than the revealed part. */
	private static final int MIN_LENGTH_FACTOR = 4;

	private static final String MASK = "*****";
	private static final String ELLIPSIS = "...";

	private SensitiveValues() {
	}

	public static String maskToken(String token) {
		return suffix(token, TOKEN_VISIBLE_CHARS);
	}

	public static String maskSecret(String secret) {
		return suffix(secret, SECRET_VISIBLE_CHARS);
	}

	/**
	 * Masks a value, keeping only its last {@code visibleChars} characters. A value shorter than
	 * {@code visibleChars * 4} characters is fully masked, so a short secret is never largely exposed.
	 *
	 * @param value the value to mask, may be {@code null}
	 * @param visibleChars the number of trailing characters to keep
	 * @return {@code "null"} for a {@code null} value, {@code "*****"} for a value that is too short,
	 * otherwise {@code "..."} followed by the last {@code visibleChars} characters
	 */
	public static String suffix(String value, int visibleChars) {
		if (value == null) {
			return "null";
		}
		if (visibleChars <= 0 || value.length() < visibleChars * MIN_LENGTH_FACTOR) {
			return MASK;
		}
		return ELLIPSIS + value.substring(value.length() - visibleChars);
	}
}
