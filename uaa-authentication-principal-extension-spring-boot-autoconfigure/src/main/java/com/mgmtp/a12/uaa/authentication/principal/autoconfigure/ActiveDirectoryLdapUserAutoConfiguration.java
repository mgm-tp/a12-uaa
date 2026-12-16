// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.autoconfigure;

import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.security.ldap.userdetails.UserDetailsContextMapper;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.autoconfigure.AuthenticationAutoConfiguration;
import com.mgmtp.a12.uaa.authentication.principal.ldap.internal.LdapPrincipalConverter;

@ConditionalOnAuthentication(AuthenticationType.ACTIVE_DIRECTORY_LDAP)
@AutoConfigureBefore(AuthenticationAutoConfiguration.class)
public class ActiveDirectoryLdapUserAutoConfiguration {

	@Bean
	@ConditionalOnMissingBean(UserDetailsContextMapper.class)
	public UserDetailsContextMapper createLdapUserConverter() {
		return new LdapPrincipalConverter();
	}

}
