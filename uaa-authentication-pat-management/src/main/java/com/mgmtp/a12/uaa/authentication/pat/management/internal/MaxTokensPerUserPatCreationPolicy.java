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

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationPolicy;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationPolicyException;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationRequest;

/**
 * Caps the number of <em>active</em> tokens a user may hold at
 * {@code mgmtp.a12.uaa.authentication.pat.max-tokens-per-user}. Revoked and expired records do not count, so a user can
 * always replace a token they no longer need.
 */
@Order(200)
public class MaxTokensPerUserPatCreationPolicy implements PatCreationPolicy {

	private final PatTokenStore tokenStore;

	private final AuthenticationProperties authenticationProperties;

	public MaxTokensPerUserPatCreationPolicy(PatTokenStore tokenStore,
			AuthenticationProperties authenticationProperties) {
		this.tokenStore = tokenStore;
		this.authenticationProperties = authenticationProperties;
	}

	@Override
	public void evaluate(String username, PatCreationRequest request) {
		int maxTokensPerUser = authenticationProperties.getPat().getMaxTokensPerUser();
		long activeTokens = tokenStore.findByUsername(username).stream()
			.filter(PatTokenRecord::isActive)
			.count();
		if (activeTokens >= maxTokensPerUser) {
			throw new PatCreationPolicyException(
					"The maximum of %d active personal access tokens is already reached. Revoke one before creating a new token."
						.formatted(maxTokensPerUser));
		}
	}
}
