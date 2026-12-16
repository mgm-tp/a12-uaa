// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security;

import java.util.Set;

public class PolicyEvaluationResult {

	private boolean passed;
	private Set<String> failedPoliciesRef;
	private Set<String> passedPoliciesRef;

	public PolicyEvaluationResult(boolean passed, Set<String> failedPoliciesRef, Set<String> passedPoliciesRef) {
		this.passed = passed;
		this.failedPoliciesRef = failedPoliciesRef;
		this.passedPoliciesRef = passedPoliciesRef;
	}

	public Set<String> getFailedPoliciesRef() {
		return failedPoliciesRef;
	}

	public boolean isPassed() {
		return passed;
	}

	public Set<String> getPassedPoliciesRef() {
		return passedPoliciesRef;
	}

	@Override
	public String toString() {
		return "RulesEvaluationResult [passed=" + passed + ", failedPoliciesRef=" + failedPoliciesRef + ", passedPoliciesRef=" + passedPoliciesRef + "]";
	}

}