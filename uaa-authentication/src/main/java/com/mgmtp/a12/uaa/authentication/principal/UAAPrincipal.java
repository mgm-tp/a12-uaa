// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

public class UAAPrincipal<T> extends User {

	private T extendedPrincipalData;

	public UAAPrincipal(String username, String password, boolean enabled, boolean accountNonExpired, boolean credentialsNonExpired, boolean accountNonLocked,
		Collection<? extends GrantedAuthority> authorities, T extendedPrincipalData) {
		super(username, password, enabled, accountNonExpired, credentialsNonExpired, accountNonLocked, authorities);
		this.extendedPrincipalData = extendedPrincipalData;
	}

	public UAAPrincipal(String username, String password, Collection<? extends GrantedAuthority> authorities) {
		super(username, password, authorities);
	}

	public UAAPrincipal(String username, String password, Collection<? extends GrantedAuthority> authorities, T extendedPrincipalData) {
		this(username, password, true, true, true, true, authorities, extendedPrincipalData);
	}

	public T getExtendedPrincipalData() {
		return extendedPrincipalData;
	}

	public void setExtendedPrincipalData(T extendedPrincipalData) {
		this.extendedPrincipalData = extendedPrincipalData;
	}

	@Override
	public String toString() {
		return "UAAUser [extendedPrincipalData=" + extendedPrincipalData + ", toString()=" + super.toString() + "]";
	}

}
