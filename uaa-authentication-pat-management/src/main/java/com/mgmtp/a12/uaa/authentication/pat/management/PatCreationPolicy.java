// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.management;

/**
 * Guard evaluated before a personal access token is created. All policy beans run, ordered by
 * {@link org.springframework.core.annotation.Order}; the first rejection aborts the creation.
 * <p>
 * Register an additional bean of this type to add an own constraint next to the built-in lifetime and quota policies.
 */
public interface PatCreationPolicy {

	/**
	 * Checks the request and throws to reject it.
	 *
	 * @param username the user the token would belong to
	 * @param request the creation request
	 * @throws PatCreationPolicyException when the request violates this policy
	 */
	void evaluate(String username, PatCreationRequest request) throws PatCreationPolicyException;
}
