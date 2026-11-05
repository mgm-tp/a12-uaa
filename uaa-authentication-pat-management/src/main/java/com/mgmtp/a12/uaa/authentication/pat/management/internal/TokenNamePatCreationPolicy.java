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
