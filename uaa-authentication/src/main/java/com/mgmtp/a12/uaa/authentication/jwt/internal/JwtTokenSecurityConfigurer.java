// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal;

import java.util.Optional;

import jakarta.inject.Inject;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.web.filter.CorsFilter;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.internal.AuthenticationTokenLocator;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalCreator;
import com.mgmtp.a12.uaa.authentication.security.UAASecurityConfigurer;
import com.mgmtp.a12.uaa.authentication.security.login.internal.UAALoginEntryPoint;

@ConditionalOnAuthentication({ AuthenticationType.LOCAL, AuthenticationType.ACTIVE_DIRECTORY_LDAP, AuthenticationType.SAML,
	AuthenticationType.UAA_ACCESS_TOKEN })
@Configuration
class JwtTokenSecurityConfigurer extends UAASecurityConfigurer<JwtTokenSecurityConfigurer> {

	@Inject
	private AuthenticationProperties authenticationProperties;
	@Inject
	private PrincipalCreator<? extends UserDetails> principalCreator;
	@Inject
	private JWTLogoutSuccessHandler jwtLogoutSuccessHandler;
	@Inject
	private JwtTokenLogoutHandler jwtTokenLogoutHandler;
	@Inject
	private AuthenticationTokenLocator authenticationTokenLocator;
	@Inject
	private JwtTokenVerifier jwtTokenVerifier;

	@Override
	public void configureHttpSecurity(final HttpSecurity http) throws Exception {
		if (authenticationProperties.getJwt().getTokenEndpoints().isEnabled()) {
			http
				.logout(configurer -> {
					configurer.logoutSuccessHandler(jwtLogoutSuccessHandler);
					String logoutUrl = authenticationProperties.getContextPath() + "/user/logout";
					LOGGER.info("Registering logout endpoint to [{}]", logoutUrl);
					configurer.logoutRequestMatcher(PathPatternRequestMatcher.withDefaults().matcher(org.springframework.http.HttpMethod.POST, logoutUrl));
					configurer.addLogoutHandler(jwtTokenLogoutHandler);
				});
		}
	}

	@Override
	public void configure(HttpSecurity builder) {
		builder.addFilterAfter(jwtTokenFilter(getAuthenticationManager(builder)), CorsFilter.class);
	}

	@Override
	protected Optional<AuthenticationProvider> createAuthenticationProvider() {
		return Optional.of(new JwtAuthenticationProvider(principalCreator, jwtTokenVerifier));
	}

	private JwtTokenAuthenticationFilter jwtTokenFilter(AuthenticationManager authenticationManager) {
		UAALoginEntryPoint loginEntryPoint = new UAALoginEntryPoint(authenticationProperties.getUnauthorizedCode());
		JwtTokenAuthenticationFilter filter = new JwtTokenAuthenticationFilter(authenticationTokenLocator, authenticationManager, loginEntryPoint);
		return filter;
	}

}
