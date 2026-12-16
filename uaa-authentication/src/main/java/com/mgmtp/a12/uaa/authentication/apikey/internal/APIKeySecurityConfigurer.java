// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.apikey.internal;

import java.util.Optional;

import jakarta.inject.Inject;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.access.intercept.AuthorizationFilter;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.apikey.APIKeyConverter;
import com.mgmtp.a12.uaa.authentication.apikey.APIKeyValidator;
import com.mgmtp.a12.uaa.authentication.internal.AuthenticationTokenLocator;
import com.mgmtp.a12.uaa.authentication.internal.HeaderAuthenticationTokenLocator;
import com.mgmtp.a12.uaa.authentication.internal.TokenType;
import com.mgmtp.a12.uaa.authentication.security.UAASecurityConfigurer;
import com.mgmtp.a12.uaa.authentication.security.login.internal.UAALoginEntryPoint;

@Configuration
@ConditionalOnAuthentication(AuthenticationType.API_KEY)
public class APIKeySecurityConfigurer extends UAASecurityConfigurer<APIKeySecurityConfigurer> {

	@Inject
	private AuthenticationProperties authenticationProperties;
	@Inject
	private APIKeyConverter apiKeyPrincipalCreator;
	@Inject
	private Optional<APIKeyValidator> apiKeyValidator;

	@Bean
	public RootCAManager rootCAManager() {
		return new RootCAManager(authenticationProperties.getApiKeyAuthorityResources());
	}

	@Override
	public void configure(HttpSecurity http) {
		AuthenticationTokenLocator locator = new HeaderAuthenticationTokenLocator(authenticationProperties.getJwt().getHeaderName(), TokenType.APIKEY);

		UAALoginEntryPoint loginEntryPoint = new UAALoginEntryPoint(authenticationProperties.getUnauthorizedCode());
		APIKeyAuthenticationFilter apiKeyAuthenticationFilter = new APIKeyAuthenticationFilter(locator,
			authenticationProperties.getContextPath(),
			authenticationProperties.getApiKeyWhiteListAccessUrlPatterns(),
			getAuthenticationManager(http), loginEntryPoint);
		http.addFilterBefore(apiKeyAuthenticationFilter, AuthorizationFilter.class);
	}

	@Override
	protected Optional<AuthenticationProvider> createAuthenticationProvider() {
		APIKeyValidator apiKeyValidator = this.apiKeyValidator.orElse(new UAAAPIKeyValidator());
		return Optional.of(new APIKeyAuthenticationProvider(apiKeyPrincipalCreator, rootCAManager(), apiKeyValidator));
	}
}
