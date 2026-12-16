// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.oauth.internal;

import java.util.Collection;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2ClaimsExtractor;
import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2GrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalProcessor;

public class UAAOauth2ClaimsExtractor implements Oauth2ClaimsExtractor {

	private static final Logger LOGGER = LoggerFactory.getLogger(UAAOauth2ClaimsExtractor.class);

	private final String userNameName;

	@Inject
	private Oauth2GrantedAuthorityConverter grantedAuthoritiesConverter;
	@Inject
	private PrincipalProcessor principalProcessor;

	public UAAOauth2ClaimsExtractor(String userNameName) {
		this.userNameName = userNameName;
	}

	@Override
	public AbstractExtendedPrincipal<?> extractClaims(Jwt token) {
		Collection<GrantedAuthority> authorities = grantedAuthoritiesConverter.convert(token);
		LOGGER.debug("Granted authorities from token [{}]", authorities);
		String userName = token.getClaimAsString(userNameName);
		return principalProcessor.createPrincipal(userName, authorities, token);
	}

}
