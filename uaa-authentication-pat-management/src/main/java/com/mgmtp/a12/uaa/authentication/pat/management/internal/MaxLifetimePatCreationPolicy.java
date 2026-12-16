// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.management.internal;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationPolicy;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationPolicyException;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationRequest;

/**
 * Rejects a requested lifetime beyond {@code mgmtp.a12.uaa.authentication.pat.max-lifetime}, and any lifetime below one
 * day.
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MaxLifetimePatCreationPolicy implements PatCreationPolicy {

	private final AuthenticationProperties authenticationProperties;

	public MaxLifetimePatCreationPolicy(AuthenticationProperties authenticationProperties) {
		this.authenticationProperties = authenticationProperties;
	}

	@Override
	public void evaluate(String username, PatCreationRequest request) {
		if (request.isNonExpiring()) {
			return;
		}
		int requestedDays = request.getExpiresInDays();
		if (requestedDays < 1) {
			throw new PatCreationPolicyException("The requested lifetime must be at least one day.");
		}
		long maxDays = authenticationProperties.getPat().getMaxLifetime().toDays();
		if (requestedDays > maxDays) {
			throw new PatCreationPolicyException("The requested lifetime of %d days exceeds the maximum of %d days."
					.formatted(requestedDays, maxDays));
		}
	}
}
