// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.internal;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Condition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.type.AnnotatedTypeMetadata;

import com.mgmtp.a12.uaa.authentication.log.internal.SensitiveValues;

public class OnOpaqueTokenCondition implements Condition {

	private static final String CONFIG_OPAQUE_INTROSPECTION_URL = "spring.security.oauth2.resourceserver.opaquetoken.introspection-uri";
	private static final String CONFIG_OPAQUE_INTROSPECTION_CLIENT_ID = "spring.security.oauth2.resourceserver.opaquetoken.client-id";
	private static final String CONFIG_OPAQUE_INTROSPECTION_CLIENT_SECRET = "spring.security.oauth2.resourceserver.opaquetoken.client-secret";
	private static final Logger LOGGER = LoggerFactory.getLogger(OnOpaqueTokenCondition.class);

	@Override
	public boolean matches(ConditionContext conditionContext, AnnotatedTypeMetadata metadata) {
		String introspectionUrl = StringUtils.upperCase(conditionContext.getEnvironment().getProperty(CONFIG_OPAQUE_INTROSPECTION_URL));
		String introspectionClientId = StringUtils.upperCase(conditionContext.getEnvironment().getProperty(CONFIG_OPAQUE_INTROSPECTION_CLIENT_ID));
		String introspectionClientSecret = conditionContext.getEnvironment().getProperty(CONFIG_OPAQUE_INTROSPECTION_CLIENT_SECRET);

		LOGGER.debug("Evaluating configured introspection url [{}]", introspectionUrl);
		LOGGER.debug("Evaluating configured introspection client-id [{}]", introspectionClientId);
		LOGGER.debug("Evaluating configured introspection client-secret [{}]", SensitiveValues.maskSecret(introspectionClientSecret));
		if (StringUtils.isBlank(introspectionUrl) || StringUtils.isBlank(introspectionClientId) || StringUtils.isBlank(introspectionClientSecret)) {
			return false;
		}
		return true;
	}

}
