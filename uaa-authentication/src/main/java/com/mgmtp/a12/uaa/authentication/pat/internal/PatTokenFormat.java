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
