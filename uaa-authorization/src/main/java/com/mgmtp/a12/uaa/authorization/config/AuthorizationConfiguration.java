// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.mgmtp.a12.uaa.authorization.ConditionalOnPolicyType;
import com.mgmtp.a12.uaa.authorization.model.PolicyType;
import com.mgmtp.a12.uaa.authorization.security.PolicyProcessorFactory;
import com.mgmtp.a12.uaa.authorization.security.spel.internal.SpelPolicyProcessorFactory;

@Configuration
public class AuthorizationConfiguration {
	@Bean
	@ConditionalOnPolicyType(PolicyType.SpEL)
	public PolicyProcessorFactory createSpelPolicyProcessor() {
		return new SpelPolicyProcessorFactory();
	}

}
