// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.spel.internal;

import java.util.List;
import java.util.Set;

import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.util.CollectionUtils;

import com.mgmtp.a12.uaa.authorization.model.Policy;
import com.mgmtp.a12.uaa.authorization.model.PolicyType;
import com.mgmtp.a12.uaa.authorization.security.PolicyProcessor;

public class SpelPolicyProcessor extends SpelGenericPolicyProcessor implements PolicyProcessor {

	public SpelPolicyProcessor(StandardEvaluationContext evaluationContext) {
		super(evaluationContext);
	}

	@Override
	public boolean executeRules(Policy policy, Object resource) {
		preloadData(policy, resource);
		boolean result = executeRules(policy.getRules(), resource);
		policy.policyExecuted(policy.getName(), result);
		return result;
	}

	@Override
	public List<String> executeRulesAndGenerateTemplate(Policy policy, Object resource) {
		throw new IllegalArgumentException("SpEL policy processor doesn't support template generation");
	}

	@Override
	public boolean executeRules(Set<String> rules, Object resource) {
		if (CollectionUtils.isEmpty(rules)) {
			return true;
		}
		return rules.stream().allMatch(rule -> spelRuleExecutor.executeRules(Set.of(rule), resource));
	}

	@Override
	public boolean supports(PolicyType policyType) {
		return PolicyType.SpEL == policyType;
	}
}
