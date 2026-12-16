// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.autoconfigure;

import jakarta.inject.Inject;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import com.mgmtp.a12.uaa.client.rest.auth.DelegatingAuthenticationFilter;
import com.mgmtp.a12.uaa.client.rest.config.DelegatingAuthenticationFilterFactory;

@ConditionalOnProperty(name = "mgmtp.a12.uaa.authentication.client.rest.authentication-type", havingValue = "DELEGATED")
public class DelegatedConfigurationFactory {

	@Inject
	private UAARestClientAutoconfigProperties uaaRestClientAutoconfigProperties;

	@Bean
	@Order(Ordered.HIGHEST_PRECEDENCE)
	public DelegatingAuthenticationFilter createDelegatedFilter() {
		return DelegatingAuthenticationFilterFactory.createDelegatingAuthenticationFilter(uaaRestClientAutoconfigProperties.getRest());
	}
}
