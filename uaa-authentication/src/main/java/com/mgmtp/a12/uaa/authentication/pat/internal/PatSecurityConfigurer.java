// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.internal;

import java.util.List;
import java.util.Optional;

import jakarta.inject.Inject;

import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.access.intercept.AuthorizationFilter;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.internal.HeaderAuthenticationTokenLocator;
import com.mgmtp.a12.uaa.authentication.internal.TokenType;
import com.mgmtp.a12.uaa.authentication.pat.PatConverter;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;
import com.mgmtp.a12.uaa.authentication.pat.PatVerificationCheck;
import com.mgmtp.a12.uaa.authentication.security.UAASecurityConfigurer;
import com.mgmtp.a12.uaa.authentication.security.login.internal.UAALoginEntryPoint;

@Configuration
@ConditionalOnAuthentication(AuthenticationType.PERSONAL_ACCESS_TOKEN)
public class PatSecurityConfigurer extends UAASecurityConfigurer<PatSecurityConfigurer> {

	@Inject
	private AuthenticationProperties authenticationProperties;

	@Inject
	private PatTokenStore patTokenStore;

	@Inject
	private PatConverter patConverter;

	@Inject
	private PasswordEncoder passwordEncoder;

	@Inject
	private Optional<List<PatVerificationCheck>> verificationChecks;

	@Override
	public void configure(HttpSecurity http) {
		HeaderAuthenticationTokenLocator locator =
				new HeaderAuthenticationTokenLocator("Authorization", TokenType.PAT);
		UAALoginEntryPoint loginEntryPoint =
				new UAALoginEntryPoint(authenticationProperties.getUnauthorizedCode());

		String contextPath = StringUtils.removeEnd(authenticationProperties.getContextPath(), "/");

		PatAuthenticationFilter filter = new PatAuthenticationFilter(
				locator,
				contextPath,
				authenticationProperties.getPat().getWhiteListAccessUrlPatterns(),
				getAuthenticationManager(http),
				loginEntryPoint);

		http.addFilterBefore(filter, AuthorizationFilter.class);
	}

	@Override
	protected Optional<AuthenticationProvider> createAuthenticationProvider() {
		List<PatVerificationCheck> checks = verificationChecks.orElse(List.of());
		return Optional.of(new PatAuthenticationProvider(patTokenStore, patConverter, passwordEncoder, checks,
				authenticationProperties.getPat().getMarkUsedThrottleInterval(),
				authenticationProperties.getPat().getTokenPrefix()));
	}
}
