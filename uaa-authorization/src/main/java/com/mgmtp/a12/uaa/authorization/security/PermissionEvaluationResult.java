// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security;

import java.util.Set;

import com.mgmtp.a12.uaa.authorization.model.PolicyAware;

public class PermissionEvaluationResult<T extends PolicyAware> {

	private T permission;
	private boolean passed;
	private Set<String> failedPolicies;
	private Set<String> passedPolicies;

	public PermissionEvaluationResult(T permission, PolicyEvaluationResult rulesEvaluationResult) {
		this.permission = permission;
		this.passed = rulesEvaluationResult.isPassed();
		this.failedPolicies = rulesEvaluationResult.getFailedPoliciesRef();
		this.passedPolicies = rulesEvaluationResult.getPassedPoliciesRef();
	}

	public T getPermission() {
		return permission;
	}

	public boolean isPassed() {
		return passed;
	}

	public Set<String> getFailedPolicies() {
		return failedPolicies;
	}

	public Set<String> getPassedPolicies() {
		return passedPolicies;
	}

	@Override
	public String toString() {
		return "PermissionEvaluationResult [permission=" + permission.getName() + ", passed=" + passed + ", failedPolicies=" + failedPolicies
			+ ", passedPolicies=" + passedPolicies + "]";
	}

}
