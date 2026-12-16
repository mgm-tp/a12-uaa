// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security;

import java.util.Set;

import com.mgmtp.a12.uaa.authorization.model.Policy;
import com.mgmtp.a12.uaa.authorization.model.RepositoryPolicy;

/**
 * Process the {@link Policy} by target filtering and rule execution. 
 */
public interface RepositoryPolicyProcessor extends GenericPolicyProcessor {

	/**
	 * Generates repository template.
	 */
	Set<String> executeRepositoryTemplate(RepositoryPolicy policy, Object reource);

}
