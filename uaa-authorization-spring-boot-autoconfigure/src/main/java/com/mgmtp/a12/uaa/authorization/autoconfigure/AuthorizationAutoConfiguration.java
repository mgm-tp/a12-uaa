// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.autoconfigure;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

import com.mgmtp.a12.uaa.authorization.AuthorizationDefinitionRepository;
import com.mgmtp.a12.uaa.authorization.AuthorizationDefinitionService;
import com.mgmtp.a12.uaa.authorization.UAASecurityBypass;
import com.mgmtp.a12.uaa.authorization.property.internal.UAADataMasking;
import com.mgmtp.a12.uaa.authorization.security.DataMasking;
import com.mgmtp.a12.uaa.authorization.security.PropertyChangesChecker;

@ComponentScan("com.mgmtp.a12.uaa.authorization")
@EnableConfigurationProperties(AuthorizationAutoconfigProperties.class)
public class AuthorizationAutoConfiguration {

	private static final Logger LOGGER = LoggerFactory.getLogger(AuthorizationAutoConfiguration.class);

	@Inject
	private AuthorizationAutoconfigProperties authorizationProperties;
	@Inject
	private AuthorizationDefinitionRepository authorizationRepository;

	@Bean
	public AuthorizationDefinitionService createAuthorizationDefinitionService() {
		LOGGER.info("Configuring Authorization [{}]", authorizationProperties);
		return new AuthorizationDefinitionService(authorizationProperties.getAuthorizationDefinition(),
			authorizationProperties.getChildAuthorizationDefinitions());
	}

	@Bean
	public UAASecurityBypass createUaaSecurityBypass() {
		return new UAASecurityBypass(authorizationProperties.getSecurityOnStartUp().isEnabled());
	}

	@Bean
	@ConditionalOnMissingBean(DataMasking.class)
	public DataMasking createDataMasking() {
		return new UAADataMasking(authorizationRepository);
	}

	@Bean
	public PropertyChangesChecker createPropertyChangesChecker() {
		return new PropertyChangesChecker(authorizationProperties.getScanEntityPackages());
	}

}
