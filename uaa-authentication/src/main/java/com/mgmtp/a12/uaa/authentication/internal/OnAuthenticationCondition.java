// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.internal;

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

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;

public class OnAuthenticationCondition implements Condition {

	private static final String CONFIG_AUTHENTICATION_TYPE = "mgmtp.a12.uaa.authentication.types";
	private static final Logger LOGGER = LoggerFactory.getLogger(OnAuthenticationCondition.class);

	@Override
	public boolean matches(ConditionContext conditionContext, AnnotatedTypeMetadata metadata) {
		String types = StringUtils.upperCase(conditionContext.getEnvironment().getProperty(CONFIG_AUTHENTICATION_TYPE));
		LOGGER.debug("Evaluating configured authentication types [{}]", types);
		if (StringUtils.isBlank(types)) {
			LOGGER.debug("Using default authentication type LOCAL");
			//we assume LOCAL as default
			types = AuthenticationType.LOCAL.name();
		}
		List<AuthenticationType> activeTypes = AuthenticationType.fromTypesList(types);
		MergedAnnotation<ConditionalOnAuthentication> conditionAnnotation = metadata.getAnnotations().get(ConditionalOnAuthentication.class);
		ConditionalOnAuthentication conditionOnAuthentication = conditionAnnotation.synthesize();
		boolean passed = CollectionUtils.containsAny(activeTypes, conditionOnAuthentication.value());
		if ((metadata instanceof ClassMetadata classMetadata) && passed) {
			LOGGER.debug("Configuration [{}] is matched for authentication types [{}]", classMetadata.getClassName(), types);
		}
		return passed;
	}

}
