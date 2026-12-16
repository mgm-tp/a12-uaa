// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat;

import java.util.Collection;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

/**
 * {@code Authentication} of a request that presented a personal access token. Its presence in the security context is
 * what tells application code that the caller authenticated with a token instead of a login.
 */
public class PatAuthentication extends AbstractAuthenticationToken {

	private final String tokenId;
	private final Object principal;

	public PatAuthentication(String tokenId, Object principal, Collection<? extends GrantedAuthority> authorities) {
		super(authorities);
		this.tokenId = tokenId;
		this.principal = principal;
		setAuthenticated(true);
	}

	public String getTokenId() {
		return tokenId;
	}

	@Override
	public Object getCredentials() {
		return null;
	}

	@Override
	public Object getPrincipal() {
		return principal;
	}
}
