// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.spel.internal;

import org.springframework.expression.spel.support.StandardEvaluationContext;

import com.mgmtp.a12.uaa.authorization.security.PolicyProcessor;
import com.mgmtp.a12.uaa.authorization.security.PolicyProcessorFactory;

public class SpelPolicyProcessorFactory implements PolicyProcessorFactory {

	@Override
	public PolicyProcessor createPolicyProcessor(StandardEvaluationContext evaluationContext) {
		return new SpelPolicyProcessor(evaluationContext);
	}

}
