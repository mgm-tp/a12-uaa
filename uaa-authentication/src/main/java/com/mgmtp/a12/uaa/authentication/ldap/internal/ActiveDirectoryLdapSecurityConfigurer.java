// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.ldap.internal;

import java.util.Optional;

import jakarta.inject.Inject;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.ldap.authentication.ad.ActiveDirectoryLdapAuthenticationProvider;
import org.springframework.security.ldap.userdetails.UserDetailsContextMapper;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationProperties.LdapProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.internal.ClassNameUtils;
import com.mgmtp.a12.uaa.authentication.internal.ManualRedirectStrategy;
import com.mgmtp.a12.uaa.authentication.internal.RedirectSupport;
import com.mgmtp.a12.uaa.authentication.internal.RedirectType;
import com.mgmtp.a12.uaa.authentication.internal.StandardJsonHandler;
import com.mgmtp.a12.uaa.authentication.security.UAASecurityConfigurer;
import com.mgmtp.a12.uaa.authentication.security.login.internal.UAAAuthenticationFailureHandler;
import com.mgmtp.a12.uaa.authentication.security.login.internal.UAAAuthenticationFilter;
import com.mgmtp.a12.uaa.authentication.security.login.internal.UAAAuthenticationSuccessHandler;

@Configuration
@ConditionalOnAuthentication(AuthenticationType.ACTIVE_DIRECTORY_LDAP)
public class ActiveDirectoryLdapSecurityConfigurer extends UAASecurityConfigurer<ActiveDirectoryLdapSecurityConfigurer> {

	@Inject
	private AuthenticationProperties authenticationProperties;
	@Inject
	private Optional<UserDetailsContextMapper> userMapper;
	@Inject
	private StandardJsonHandler standardJsonHandler;
	@Inject
	@RedirectType(type = RedirectType.Type.LOGIN)
	private RedirectSupport loginRedirectSupport;

	@Override
	public void configure(HttpSecurity builder) {
		if (authenticationProperties.getJwt().getTokenEndpoints().isEnabled()) {
			builder
				.addFilterBefore(createAdAuthenticationFilter(getAuthenticationManager(builder)), UsernamePasswordAuthenticationFilter.class);
			LOGGER.info("ACTIVE_DIRECTORY_LDAP: Using context mapper: [{}]", ClassNameUtils.resolveShortClassName(userMapper));
		}
	}

	@Override
	protected Optional<AuthenticationProvider> createAuthenticationProvider() {
		LdapProperties ldapProperties = authenticationProperties.getLdap();
		ActiveDirectoryLdapAuthenticationProvider provider =
			new ActiveDirectoryLdapAuthenticationProvider(ldapProperties.getDomain(), ldapProperties.getUrl(), ldapProperties.getRootDn());
		provider.setConvertSubErrorCodesToExceptions(true);
		provider.setUseAuthenticationRequestCredentials(true);
		provider.setSearchFilter(ldapProperties.getSearchFilter());
		userMapper.ifPresent(mapper -> provider.setUserDetailsContextMapper(mapper));
		DelegatedActiveDirectoryLdapAuthenticationProvider delegatedLdapAuthenticationProvider =
			new DelegatedActiveDirectoryLdapAuthenticationProvider(provider);
		return Optional.of(delegatedLdapAuthenticationProvider);
	}

	private UAAAuthenticationFilter createAdAuthenticationFilter(AuthenticationManager authenticationManager) {
		UAAAuthenticationFilter filter =
			new UAAAuthenticationFilter(authenticationProperties.getContextPath(), loginRedirectSupport, authenticationManager, standardJsonHandler,
				AuthenticationType.ACTIVE_DIRECTORY_LDAP);
		filter.setAuthenticationSuccessHandler(createAuthenticationSuccessHandler());
		filter.setAuthenticationFailureHandler(createAuthenticationFailureHandler());
		return filter;
	}

	@Bean
	public UAAAuthenticationSuccessHandler createAuthenticationSuccessHandler() {
		return new UAAAuthenticationSuccessHandler(new ManualRedirectStrategy());
	}

	private AuthenticationFailureHandler createAuthenticationFailureHandler() {
		return new UAAAuthenticationFailureHandler();
	}

}
