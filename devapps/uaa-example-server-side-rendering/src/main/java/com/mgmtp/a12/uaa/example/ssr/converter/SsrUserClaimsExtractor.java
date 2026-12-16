// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.ssr.converter;

import java.util.Collection;

import jakarta.inject.Inject;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2ClaimsExtractor;
import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2GrantedAuthorityConverter;
import com.mgmtp.a12.uaa.example.ssr.principal.ExtendedPrincipal;

@Component
public class SsrUserClaimsExtractor implements Oauth2ClaimsExtractor {

	@Inject
	private Oauth2GrantedAuthorityConverter grantedAuthoritiesConverter;

	@Override
	public UserDetails extractClaims(Jwt token) {
		Collection<GrantedAuthority> authorities = grantedAuthoritiesConverter.convert(token);
		ExtendedPrincipal user = new ExtendedPrincipal(token.getClaimAsString("preferred_username"), "N/A", authorities, null);
		return user;
	}

}
