// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.anonymous.internal;

import java.util.List;
import java.util.stream.Collectors;

//import com.mgmtp.a12.uaa.authentication.local.internal.LocalAuthenticationProvider;
import jakarta.inject.Inject;

import org.apache.commons.collections.CollectionUtils;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.anonymous.AnonymousPrincipalAdapter;
import com.mgmtp.a12.uaa.authentication.security.UAASecurityConfigurer;

@Configuration
@ConditionalOnAuthentication(AuthenticationType.ANONYMOUS)
public class AnonymousSecurityConfigurer extends UAASecurityConfigurer<AnonymousSecurityConfigurer> {

	@Inject
	private AuthenticationProperties authenticationProperties;

	@Inject
	private AnonymousPrincipalAdapter anonymousPrincipalFactory;

	@Override
	public void configureHttpSecurity(HttpSecurity http) throws Exception {
		List<String> anonymousUrls = authenticationProperties.getAnonymous().getAccess().getUrls();
		if (CollectionUtils.isNotEmpty(anonymousUrls)) {
			http.authorizeHttpRequests((authorize) -> {
				anonymousUrls.forEach(anonymousUrl -> authorize.requestMatchers(PathPatternRequestMatcher.withDefaults().matcher(anonymousUrl)).permitAll());
			});
		}

		List<GrantedAuthority> authorities =
			authenticationProperties.getAnonymous().getRoles().stream().map(SimpleGrantedAuthority::new).collect(Collectors.toList());
		http
			.anonymous(customizer -> {
				customizer.principal(anonymousPrincipalFactory.createPrincipal(authorities));
				customizer.authorities(authorities);
			});

		LOGGER.debug("Anonymous access enabled with configuration [{}] ", authenticationProperties.getAnonymous());
	}
}
