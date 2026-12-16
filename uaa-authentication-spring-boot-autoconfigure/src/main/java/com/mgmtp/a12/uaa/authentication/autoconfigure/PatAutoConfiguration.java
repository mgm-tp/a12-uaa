// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.autoconfigure;

import jakarta.inject.Inject;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;
import com.mgmtp.a12.uaa.authentication.pat.internal.CacheablePatTokenStore;
import com.mgmtp.a12.uaa.authentication.pat.internal.PatSecurityConfigurer;
import com.mgmtp.a12.uaa.authentication.pat.internal.PatTokenConfig;
import com.mgmtp.a12.uaa.authentication.pat.internal.SimplePatTokenStore;

/**
 * Wires personal access token authentication: the token store, the password encoder, and — through the imports — the
 * security filter, the authentication provider, the optional caching decorator and the optional clean-up job.
 */
@Configuration
@ConditionalOnAuthentication(AuthenticationType.PERSONAL_ACCESS_TOKEN)
@Import({ PatSecurityConfigurer.class, PatTokenConfig.class })
public class PatAutoConfiguration {

	@Inject
	private AuthenticationProperties authenticationProperties;

	/**
	 * In-memory store for development, suppressed by a {@link PatTokenStore} the project declares.
	 * <p>
	 * {@link CacheablePatTokenStore} is {@code ignored} because it is a decorator, not an implementation — otherwise
	 * switching caching on would take away the very store the decorator wraps.
	 */
	@Bean
	@ConditionalOnMissingBean(value = PatTokenStore.class, ignored = CacheablePatTokenStore.class)
	public PatTokenStore simplePatTokenStore() {
		return new SimplePatTokenStore();
	}

	@Bean
	@ConditionalOnMissingBean(PasswordEncoder.class)
	public PasswordEncoder patPasswordEncoder() {
		return new BCryptPasswordEncoder(authenticationProperties.getPat().getBcryptStrength());
	}
}
