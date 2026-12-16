// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.autoconfigure;

import jakarta.inject.Inject;

import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.userdetails.UserDetailsService;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.autoconfigure.AuthenticationAutoConfiguration;
import com.mgmtp.a12.uaa.authentication.local.LocalAuthenticationService;
import com.mgmtp.a12.uaa.authentication.principal.PropertyExtractor;
import com.mgmtp.a12.uaa.authentication.principal.local.internal.UAALocalAuthenticationServiceImpl;
import com.mgmtp.a12.uaa.authentication.user.LocalUser;
import com.mgmtp.a12.uaa.authentication.user.LocalUserLoader;
import com.mgmtp.a12.uaa.authentication.user.LocalUserManager;
import com.mgmtp.a12.uaa.authentication.user.internal.LocalUserPropertyExtractor;
import com.mgmtp.a12.uaa.authentication.user.internal.UAALocalUserLoader;
import com.mgmtp.a12.uaa.authentication.user.internal.UAALocalUserManager;
import com.mgmtp.a12.uaa.authentication.user.internal.UAAUserDetailsService;

@ConditionalOnAuthentication(AuthenticationType.LOCAL)
@AutoConfigureBefore(AuthenticationAutoConfiguration.class)
public class LocalUserAutoConfiguration {

	@Inject
	private AuthenticationPrincipalExtensionProperties authenticationUserProperties;

	@Bean
	@ConditionalOnMissingBean(LocalAuthenticationService.class)
	public LocalAuthenticationService<?> localAuthenticationFactory() {
		return new UAALocalAuthenticationServiceImpl();
	}

	@Bean
	@ConditionalOnMissingBean(UserDetailsService.class)
	public UserDetailsService localUserDetailsService() {
		return new UAAUserDetailsService();
	}

	@Bean
	@ConditionalOnMissingBean(LocalUserManager.class)
	public LocalUserManager localUserManager() {
		return new UAALocalUserManager(authenticationUserProperties.getLocalConfig().getUserResources());
	}

	@Bean
	@ConditionalOnMissingBean(LocalUserLoader.class)
	public LocalUserLoader<LocalUser> localUserLoader() {
		return new UAALocalUserLoader<LocalUser>(LocalUser.class);
	}

	@Bean
	public PropertyExtractor<LocalUser> localUserPropertyExtractor() {
		return new LocalUserPropertyExtractor<LocalUser>();
	}

}
