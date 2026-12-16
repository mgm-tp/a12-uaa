// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.management.internal;

import org.springframework.core.annotation.Order;

import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationPolicy;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationPolicyException;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationRequest;

/**
 * Rejects a creation request without a token name, and a name longer than {@value #MAX_NAME_LENGTH} characters. The name
 * is what the owner recognizes a token by in the token list, so an empty one makes a token unrevocable in practice.
 */
@Order(100)
public class TokenNamePatCreationPolicy implements PatCreationPolicy {

	/**
	 * Upper bound of the token name, chosen so the name fits a {@code varchar(255)} column of a token store.
	 */
	public static final int MAX_NAME_LENGTH = 255;

	@Override
	public void evaluate(String username, PatCreationRequest request) {
		String name = request.getName();
		if (name == null || name.isBlank()) {
			throw new PatCreationPolicyException("A token name is required.");
		}
		if (name.length() > MAX_NAME_LENGTH) {
			throw new PatCreationPolicyException("The token name must not exceed %d characters."
					.formatted(MAX_NAME_LENGTH));
		}
	}
}
