// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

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
