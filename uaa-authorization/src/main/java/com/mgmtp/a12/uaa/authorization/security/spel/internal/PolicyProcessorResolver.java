// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.spel.internal;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.expression.spel.support.StandardEvaluationContext;

import com.mgmtp.a12.uaa.authorization.model.PolicyType;
import com.mgmtp.a12.uaa.authorization.security.PolicyProcessor;
import com.mgmtp.a12.uaa.authorization.security.PolicyProcessorFactory;

public class PolicyProcessorResolver {

	private List<PolicyProcessor> policyProcessors;

	public PolicyProcessorResolver(List<PolicyProcessorFactory> policyProcessorFactories, StandardEvaluationContext standardEvaluationContext) {
		policyProcessors = policyProcessorFactories.stream()
			.map(factory -> factory.createPolicyProcessor(standardEvaluationContext))
			.collect(Collectors.toList());

	}

	public PolicyProcessor resolvePolicyProcessor(PolicyType policyType) {
		return policyProcessors.stream()
			.filter(processor -> processor.supports(policyType))
			.findFirst().orElseThrow(() -> new IllegalStateException("No processor for policy type [%s]".formatted(policyType)));
	}

}
