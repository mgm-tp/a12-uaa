// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.config.internal;

import java.util.List;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.annotation.MergedAnnotation;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.core.type.ClassMetadata;

import com.mgmtp.a12.uaa.authorization.ConditionalOnPolicyType;
import com.mgmtp.a12.uaa.authorization.model.PolicyType;

public class OnPolicyTypeCondition implements Condition {

	private static final String CONFIG_POLICY_TYPES = "mgmtp.a12.uaa.authorization.policy.types";
	private static final Logger LOGGER = LoggerFactory.getLogger(OnPolicyTypeCondition.class);

	@Override
	public boolean matches(ConditionContext conditionContext, AnnotatedTypeMetadata metadata) {
		String types = conditionContext.getEnvironment().getProperty(CONFIG_POLICY_TYPES);
		LOGGER.debug("Evaluating configured policy types [{}]", types);
		if (StringUtils.isBlank(types)) {
			LOGGER.debug("Using default PolicyType type SpEL");
			types = PolicyType.SpEL.name();
		}
		List<PolicyType> activeTypes = PolicyType.fromTypesList(types);
		MergedAnnotation<ConditionalOnPolicyType> conditionAnnotation = metadata.getAnnotations().get(ConditionalOnPolicyType.class);
		ConditionalOnPolicyType conditionOnAuthentication = conditionAnnotation.synthesize();
		boolean passed = CollectionUtils.containsAny(activeTypes, conditionOnAuthentication.value());
		if ((metadata instanceof ClassMetadata classMetadata) && passed) {
			LOGGER.debug("Configuration [{}] is matched for policy types [{}]", classMetadata.getClassName(), types);
		}
		return passed;
	}

}
