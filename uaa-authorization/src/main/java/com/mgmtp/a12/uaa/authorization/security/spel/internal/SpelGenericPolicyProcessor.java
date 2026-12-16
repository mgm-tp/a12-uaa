// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.spel.internal;

import java.util.List;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.util.CollectionUtils;

import com.mgmtp.a12.uaa.authorization.model.AbstractPolicy;
import com.mgmtp.a12.uaa.authorization.security.GenericPolicyProcessor;

public abstract class SpelGenericPolicyProcessor implements GenericPolicyProcessor {

	private static final Logger LOGGER = LoggerFactory.getLogger(SpelGenericPolicyProcessor.class);

	protected SpelRuleExecutor spelRuleExecutor;
	protected StandardEvaluationContext standardEvaluationContext;

	protected SpelGenericPolicyProcessor(StandardEvaluationContext evaluationContext) {
		this.spelRuleExecutor = new SpelRuleExecutor(evaluationContext);
		standardEvaluationContext = evaluationContext;
	}

	@Override
	public boolean targetFilter(AbstractPolicy policy, Object resource) {
		String targetFilterExpression = policy.getTarget();
		boolean policyPassed = true;
		if (StringUtils.isNotBlank(targetFilterExpression)) {
			LOGGER.debug("Applying filter [{}] in context[{}]", targetFilterExpression, standardEvaluationContext.hashCode());
			policyPassed = spelRuleExecutor.executeRules(Set.of(targetFilterExpression), resource);
		}
		policy.targetExecuted(policy.getName(), policyPassed);
		return policyPassed;
	}

	protected void preloadData(AbstractPolicy policy, Object resource) {
		List<String> dataPreload = policy.getDataPreload();
		if (!CollectionUtils.isEmpty(dataPreload)) {
			dataPreload.stream()
				.forEach(preloadItem -> {
					//Expression expression = parser.parseExpression(preloadItem);
					LOGGER.debug("Preloading data [{}] in context[{}]", preloadItem, standardEvaluationContext.hashCode());
					try {
						spelRuleExecutor.executeExpression(preloadItem, resource, Object.class);
					} catch (Exception e) {
						//all pre-loads must pass
						LOGGER.warn("Expression failed to execute [{}], {}", preloadItem, e.getMessage());
					}
				});
		}
	}

}
