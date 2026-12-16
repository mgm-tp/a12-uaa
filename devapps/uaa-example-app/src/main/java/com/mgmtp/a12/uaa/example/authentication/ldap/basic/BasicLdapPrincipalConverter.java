// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.authentication.ldap.basic;

import java.util.Collection;

import jakarta.inject.Inject;

import org.springframework.context.annotation.Profile;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.ldap.userdetails.UserDetailsContextMapper;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.local.UAAExtendedPrincipalDataLoader;
import com.mgmtp.a12.uaa.example.principal.basic.BasicPrincipal;

@Component
@Profile("!principal")
@ConditionalOnAuthentication(AuthenticationType.ACTIVE_DIRECTORY_LDAP)
public class BasicLdapPrincipalConverter implements UserDetailsContextMapper {

	@Inject
	private UAAExtendedPrincipalDataLoader extendedPrincipalDataLoader;

	@Override
	public UserDetails mapUserFromContext(DirContextOperations ctx, String username, Collection<? extends GrantedAuthority> authorities) {
		return new BasicPrincipal(username, "****", authorities, extendedPrincipalDataLoader.loadExtendedPrincipalData(username));
	}

	@Override
	public void mapUserToContext(UserDetails user, DirContextAdapter ctx) {
		// nothing
	}
}
