// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.authentication.oauth2.basic;

import java.util.Collection;

import jakarta.inject.Inject;

import org.springframework.context.annotation.Profile;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.local.UAAExtendedPrincipalDataLoader;
import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2ClaimsExtractor;
import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2GrantedAuthorityConverter;
import com.mgmtp.a12.uaa.example.principal.basic.BasicPrincipal;

@Component
@Profile("!principal")
@ConditionalOnAuthentication(AuthenticationType.OAUTH2)
public class BasicOauth2ClaimsExtractor implements Oauth2ClaimsExtractor {

	@Inject
	private Oauth2GrantedAuthorityConverter grantedAuthoritiesConverter;

	@Inject
	private UAAExtendedPrincipalDataLoader extendedPrincipalDataLoader;

	@Override
	public UserDetails extractClaims(Jwt token) {
		Collection<GrantedAuthority> authorities = grantedAuthoritiesConverter.convert(token);
		String userName = token.getClaimAsString("preferred_username");
		return new BasicPrincipal(userName, "****", authorities, extendedPrincipalDataLoader.loadExtendedPrincipalData(userName));
	}

}
