// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.oauth2.internal;

import java.util.Collection;
import java.util.Optional;

import jakarta.inject.Inject;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2ClaimsExtractor;
import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2GrantedAuthorityConverter;

public class Oauth2JwtAuthenticationTokenConverter implements Converter<Jwt, Oauth2JwtAuthenticationToken> {

	@Inject
	private Oauth2GrantedAuthorityConverter grantedAuthoritiesConverter;

	@Inject
	private Optional<Oauth2ClaimsExtractor> claimExtractor;

	@Override
	public Oauth2JwtAuthenticationToken convert(Jwt source) {
		Object principal = source;
		if (claimExtractor.isPresent()) {
			principal = claimExtractor.get().extractClaims(source);
		}
		Collection<GrantedAuthority> authorities = grantedAuthoritiesConverter.convert(source);
		return new Oauth2JwtAuthenticationToken(source, principal, authorities);
	}

}
