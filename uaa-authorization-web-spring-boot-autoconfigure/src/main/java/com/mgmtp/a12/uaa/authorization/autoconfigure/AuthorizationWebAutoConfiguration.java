// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.autoconfigure;

import java.util.List;

import jakarta.inject.Inject;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

import com.mgmtp.a12.uaa.authentication.security.FilterRegistration;
import com.mgmtp.a12.uaa.authentication.security.internal.UriAuthorizationFilterRegistration;
import com.mgmtp.a12.uaa.authorization.AuthorizationService;
import com.mgmtp.a12.uaa.authorization.autoconfigure.security.AuthorizationContextCleanerFilter;
import com.mgmtp.a12.uaa.authorization.autoconfigure.security.UriAuthorizationFilter;

@EnableConfigurationProperties(AuthorizationWebProperties.class)
public class AuthorizationWebAutoConfiguration {
	@Inject
	private AuthorizationService authorizationService;

	@Inject
	private AuthorizationWebProperties webProperties;

	@Bean
	UriAuthorizationFilterRegistration uriAuthorizationFilterRegistration() {
		List<FilterRegistration> result = webProperties.getUriSecuredContexts().stream()
			.map(securedContext -> new FilterRegistration(securedContext.getPath(), createUriAuthorizationFilter(securedContext.getScope())))
			.toList();
		return new UriAuthorizationFilterRegistration(result);
	}

	@Bean
	FilterRegistration authorizationContextCleaner() {
		return new FilterRegistration("/**", new AuthorizationContextCleanerFilter());
	}

	private UriAuthorizationFilter createUriAuthorizationFilter(String scopeName) {
		return new UriAuthorizationFilter(authorizationService, scopeName);
	}
}
