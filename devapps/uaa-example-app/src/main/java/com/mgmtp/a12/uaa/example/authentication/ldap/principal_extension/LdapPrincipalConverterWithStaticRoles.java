// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.authentication.ldap.principal_extension;

import java.util.Arrays;
import java.util.Collection;

import jakarta.inject.Inject;

import org.springframework.context.annotation.Profile;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.ldap.userdetails.LdapUserDetailsMapper;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalProcessor;
import com.mgmtp.a12.uaa.authentication.principal.Role;

@Component
@ConditionalOnAuthentication(AuthenticationType.ACTIVE_DIRECTORY_LDAP)
@Profile("principal")
public class LdapPrincipalConverterWithStaticRoles extends LdapUserDetailsMapper {
	
	@Inject
	private PrincipalProcessor principalProcessor;

	@Override
	public UserDetails mapUserFromContext(DirContextOperations ctx, String userName, Collection<? extends GrantedAuthority> authorities) {
		authorities = createAuthorities(userName);
		return principalProcessor.createPrincipal(userName, authorities, ctx);
	}

	@Override
	public void mapUserToContext(UserDetails user, DirContextAdapter ctx) {
		super.mapUserToContext(user, ctx);
	}

	private Collection<? extends GrantedAuthority> createAuthorities(String username) {
		return (("admin".equals(username))
			? Arrays.asList(new Role.Builder("Admin").build(), new Role.Builder("Manager").build(), new Role.Builder("Reviewer").build())
			: Arrays.asList(new Role.Builder("Reviewer").build()));

	}

}
