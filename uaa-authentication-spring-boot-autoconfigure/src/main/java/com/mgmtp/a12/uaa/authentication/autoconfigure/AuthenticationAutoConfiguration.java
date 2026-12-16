// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.autoconfigure;

import jakarta.inject.Inject;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.ldap.userdetails.UserDetailsContextMapper;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationProperties.JwtProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.anonymous.AnonymousPrincipalAdapter;
import com.mgmtp.a12.uaa.authentication.anonymous.internal.PlainAnonymousPrincipalAdapter;
import com.mgmtp.a12.uaa.authentication.internal.AuthenticationConfiguration;
import com.mgmtp.a12.uaa.authentication.jwt.encryption.DataEncoder;
import com.mgmtp.a12.uaa.authentication.jwt.encryption.internal.BypassingEncoder;
import com.mgmtp.a12.uaa.authentication.jwt.encryption.internal.DeflateEncoder;
import com.mgmtp.a12.uaa.authentication.jwt.encryption.internal.HuffmanEncoder;
import com.mgmtp.a12.uaa.authentication.ldap.internal.UAALdapUserDetailMapper;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalAdapter;
import com.mgmtp.a12.uaa.authentication.principal.internal.AuthenticationPrincipalAdapter;

@EnableScheduling
@Import(AuthenticationConfiguration.class)
@EnableConfigurationProperties({ AuthenticationAutoconfigProperties.class })
public class AuthenticationAutoConfiguration {

	@Inject
	private AuthenticationAutoconfigProperties authenticationAutoconfigProperties;

	/**
	 * Encoder of the token claims, used by both the token generator and the token verifier. The bean keeps its original
	 * name {@code bypassingEncoder}, so applications overriding it by name keep working.
	 */
	@Bean("bypassingEncoder")
	@SuppressWarnings("removal")
	public DataEncoder dataEncoder() {
		JwtProperties jwtProperties = authenticationAutoconfigProperties.getAuthentication().getJwt();
		if (jwtProperties.getTokenCompression().isEnabled()) {
			return new DeflateEncoder();
		}
		if (jwtProperties.getCompressUser().isEnabled()) {
			return new HuffmanEncoder();
		}
		return new BypassingEncoder();
	}

	@ConditionalOnMissingBean(AnonymousPrincipalAdapter.class)
	@Bean
	@ConditionalOnAuthentication(AuthenticationType.ANONYMOUS)
	public AnonymousPrincipalAdapter anonymousPrincipalFactory() {
		return new PlainAnonymousPrincipalAdapter();
	}

	@Bean
	public AuthenticationProperties authenticationProperties() {
		return authenticationAutoconfigProperties.getAuthentication();
	}

	@Bean
	@ConditionalOnMissingBean(PrincipalAdapter.class)
	@Order(Ordered.LOWEST_PRECEDENCE)
	public PrincipalAdapter<? extends UserDetails> authenticationPrincipalAdapter() {
		return new AuthenticationPrincipalAdapter();
	}

	@Bean
	@ConditionalOnMissingBean(UserDetailsContextMapper.class)
	public UserDetailsContextMapper ldapUserDetailsMapper() {
		return new UAALdapUserDetailMapper();
	}
}
