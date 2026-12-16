// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.ldap.internal;

import java.util.Collection;

import jakarta.inject.Inject;

import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.ldap.userdetails.LdapUserDetailsMapper;

import com.mgmtp.a12.uaa.authentication.principal.PrincipalProcessor;

/**
 * Create a compatible user based on {@link UserDetails} with services. 
 */
public class LdapPrincipalConverter extends LdapUserDetailsMapper {

	@Inject
	private PrincipalProcessor principalProcessor;

	@Override
	public UserDetails mapUserFromContext(DirContextOperations ctx, String userName, Collection<? extends GrantedAuthority> authorities) {
		return principalProcessor.createPrincipal(userName, authorities, ctx);
	}

	@Override
	public void mapUserToContext(UserDetails user, DirContextAdapter ctx) {
		super.mapUserToContext(user, ctx);
	}

}
