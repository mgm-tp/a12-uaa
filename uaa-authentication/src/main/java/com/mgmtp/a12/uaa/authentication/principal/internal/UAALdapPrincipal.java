// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.internal;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;

import com.mgmtp.a12.uaa.authentication.principal.UAAPrincipal;

public class UAALdapPrincipal<T> extends UAAPrincipal<T> {
	private String dn;

	public UAALdapPrincipal(String username, String password, boolean enabled, boolean accountNonExpired, boolean credentialsNonExpired,
		boolean accountNonLocked,
		Collection<? extends GrantedAuthority> authorities, T extendedPrincipalData, String dn) {
		super(username, password, enabled, accountNonExpired, credentialsNonExpired, accountNonLocked, authorities, extendedPrincipalData);
		this.dn = dn;
	}

	public static UAALdapPrincipal<?> createLdapUser(UAAPrincipal<?> user) {
		return new UAALdapPrincipal(user.getUsername(), user.getPassword(), user.isEnabled(), user.isAccountNonExpired(),
			user.isCredentialsNonExpired(), user.isAccountNonLocked(), user.getAuthorities(), user.getExtendedPrincipalData(), null);
	}

	public void setDn(String dn) {
		this.dn = dn;
	}

	public String getDn() {
		return this.dn;
	}

}
