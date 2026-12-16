// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.authentication.oauth2.basic;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2GrantedAuthorityConverter;

@Component
@Profile("!principal")
@ConditionalOnAuthentication(AuthenticationType.OAUTH2)
public class ProjectGrantedAuthorityConverter implements Oauth2GrantedAuthorityConverter {

	@Override
	public Collection<GrantedAuthority> convert(Jwt source) {
		List authorities = new ArrayList();
		Map<String, Object> realmAccess = source.getClaimAsMap("realm_access");
		List<String> roles = (List<String>) realmAccess.get("roles");
		for (String roleName : roles) {
			authorities.add(new SimpleGrantedAuthority(roleName));
		}
		return authorities;
	}

}
