// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.ldap.internal;

import java.util.Collection;
import java.util.Optional;

import jakarta.inject.Inject;

import org.springframework.ldap.core.DirContextOperations;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.ldap.userdetails.LdapUserDetailsImpl;
import org.springframework.security.ldap.userdetails.LdapUserDetailsMapper;

import com.mgmtp.a12.uaa.authentication.local.UAAExtendedPrincipalDataLoader;
import com.mgmtp.a12.uaa.authentication.principal.internal.UAALdapPrincipal;

public class UAALdapUserDetailMapper extends LdapUserDetailsMapper {

	private static final String DEFAULT_PASSWORD = "***";

	@Inject
	private Optional<UAAExtendedPrincipalDataLoader> extendedPrincipalDataLoader;

	@Override
	public UserDetails mapUserFromContext(DirContextOperations ctx, String userName, Collection<? extends GrantedAuthority> authorities) {
		LdapUserDetailsImpl userDetails = (LdapUserDetailsImpl) super.mapUserFromContext(ctx, userName, authorities);
		Object extendedUserData = extendedPrincipalDataLoader.map(loader -> loader.loadExtendedPrincipalData(userName)).orElse(null);
		return new UAALdapPrincipal<>(userDetails.getUsername(), DEFAULT_PASSWORD, userDetails.isEnabled(), userDetails.isAccountNonExpired(),
			userDetails.isCredentialsNonExpired(), userDetails.isAccountNonLocked(), userDetails.getAuthorities(), extendedUserData, userDetails.getDn());
	}

}
