// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

import java.util.Set;

public class AuthorizationModelFactory {

	public static Permission createPermissionWithPolicyRefs(String name, Set<String> policyRefs) {
		Permission permission = new Permission();
		permission.setName(name);
		permission.setPolicyRefs(policyRefs);
		return permission;
	}
	
	public static Permission createPermission(Set<String> policies) {
		Permission permission = new Permission();
		permission.setPolicies(policies);
		return permission;
	}
	
	public static PropertyPermission createPropertyPermissionWithPolicyRefs(String name, Set<String> policyRefs) {
		PropertyPermission permission = new PropertyPermission();
		permission.setName(name);
		permission.setPolicyRefs(policyRefs);
		return permission;
	}
	
	public static Policy createPolicy(String name, Set<String> rules) {
		Policy policy = new Policy();
		policy.setName(name);
		policy.setRules(rules);
		return policy;
	}

}
