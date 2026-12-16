// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.autoconfigure;

import jakarta.inject.Inject;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

import com.mgmtp.a12.connector.rest.RestGetConnector;
import com.mgmtp.a12.connector.rest.RestPostConnector;
import com.mgmtp.a12.uaa.client.rest.AuthenticationRestClient;
import com.mgmtp.a12.uaa.client.rest.AuthorizationRestClient;

@ComponentScan(basePackages = { "com.mgmtp.a12.uaa.client.rest" })
@EnableConfigurationProperties(UAARestClientAutoconfigProperties.class)
public class UaaRestClientAutoconfiguration {

	@Inject
	private UAARestClientAutoconfigProperties uaaRestClientAutoconfigProperties;
	@Inject
	private RestGetConnector getConnector;
	@Inject
	private RestPostConnector postConnector;

	@Bean
	public static SelfconfigurationBeanPostProcessor createBeanPostProcessor() {
		return new SelfconfigurationBeanPostProcessor();
	}

	@Bean
	@ConditionalOnMissingBean(AuthenticationRestClient.class)
	public AuthenticationRestClient authenticationRestClient() {
		return new AuthenticationRestClient(uaaRestClientAutoconfigProperties.getRest().getUaaBase().getUrl(), getConnector, postConnector);
	}

	@Bean
	@ConditionalOnMissingBean(AuthorizationRestClient.class)
	public AuthorizationRestClient authorizationRestClient() {
		return new AuthorizationRestClient(uaaRestClientAutoconfigProperties.getRest().getUaaBase().getUrl(), getConnector);
	}

}
