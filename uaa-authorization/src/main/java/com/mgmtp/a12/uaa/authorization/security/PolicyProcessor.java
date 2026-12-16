// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security;

import java.util.List;
import java.util.Set;

import com.mgmtp.a12.uaa.authorization.model.Policy;
import com.mgmtp.a12.uaa.authorization.model.PolicyType;

/**
 * Process the {@link Policy} by target filtering and rule execution. 
 */
public interface PolicyProcessor extends GenericPolicyProcessor {

	/**
	 * Execute policy rules. Before executing the rules it pre-loads a data fin supported. 
	 */
	boolean executeRules(Policy policy, Object resource);
	
	List<String> executeRulesAndGenerateTemplate(Policy policy, Object resource);

	/**
	 * The same method like {@link #executeRules(Policy, Object)} but for inline policies from permission(s)  
	 */
	boolean executeRules(Set<String> rules, Object resource);

	boolean supports(PolicyType policyType);
}
