// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.ldap.internal;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.security.login.internal.TypedUsernamePasswordAuthenticationToken;

public class DelegatedActiveDirectoryLdapAuthenticationProvider implements AuthenticationProvider {

	private AuthenticationProvider delegate;

	public DelegatedActiveDirectoryLdapAuthenticationProvider(AuthenticationProvider delegate) {
		this.delegate = delegate;
	}

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		TypedUsernamePasswordAuthenticationToken<?> localToken = (TypedUsernamePasswordAuthenticationToken<?>) authentication;
		if (localToken.getType() != AuthenticationType.ACTIVE_DIRECTORY_LDAP) {
			return null;
		}
		return delegate.authenticate(authentication);
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return authentication.equals(TypedUsernamePasswordAuthenticationToken.class);
	}

}
