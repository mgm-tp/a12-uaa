// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.security.login.internal;

import java.util.Collection;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;

public class TypedUsernamePasswordAuthenticationToken<T> extends UsernamePasswordAuthenticationToken {

	private AuthenticationType type;
	private T authenticationData;

	public TypedUsernamePasswordAuthenticationToken(Object principal, Object credentials, AuthenticationType type,
		Collection<? extends GrantedAuthority> authorities) {
		super(principal, credentials, authorities);
		this.type = type;
	}

	public TypedUsernamePasswordAuthenticationToken(Object principal, Object credentials, AuthenticationType type) {
		super(principal, credentials);
		this.type = type;

	}

	public AuthenticationType getType() {
		return type;
	}

	public T getAuthenticationData() {
		return authenticationData;
	}

	public void setAuthenticationData(T authenticationData) {
		this.authenticationData = authenticationData;
	}

	@Override
	public String toString() {
		return "TypedUsernamePasswordAuthenticationToken [type=" + type + ", toString()=" + super.toString() + "]";
	}

}
