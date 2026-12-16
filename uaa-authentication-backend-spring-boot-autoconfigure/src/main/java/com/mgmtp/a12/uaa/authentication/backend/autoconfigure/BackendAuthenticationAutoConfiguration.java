// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.backend.autoconfigure;

import jakarta.inject.Inject;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

import com.mgmtp.a12.uaa.authentication.backend.AuthenticatedUserLoader;
import com.mgmtp.a12.uaa.authentication.backend.BackendAuthenticationService;
import com.mgmtp.a12.uaa.authentication.backend.internal.BackendUserLoader;

@ComponentScan("com.mgmtp.a12.uaa.authentication.backend")
@EnableConfigurationProperties(BackendAuthenticationAutoconfigProperties.class)
public class BackendAuthenticationAutoConfiguration {

	@Inject
	private BackendAuthenticationAutoconfigProperties configuration;

	@Bean
	public BackendAuthenticationService createBackendAuthenticationService() {
		return new BackendAuthenticationService(configuration.isEnabled());
	}

	@Bean
	@ConditionalOnMissingBean(AuthenticatedUserLoader.class)
	public AuthenticatedUserLoader createBackendUserLoader() {
		return new BackendUserLoader(configuration.getGrantSuperUserPrivileges().isEnabled());
	}
}
