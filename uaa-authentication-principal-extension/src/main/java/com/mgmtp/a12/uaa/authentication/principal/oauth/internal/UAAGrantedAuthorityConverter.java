// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.oauth.internal;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2GrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.principal.Role;


public class UAAGrantedAuthorityConverter implements Oauth2GrantedAuthorityConverter {
	private final String realmAccessName;
	private final String rolesName;

	public UAAGrantedAuthorityConverter(String realmAccessName, String rolesName) {
		super();
		this.realmAccessName = realmAccessName;
		this.rolesName = rolesName;
	}

	public Collection<GrantedAuthority> convert(Jwt source) {
		Stream<String> rolesStream = Optional.of(source)
			.map(s -> s.getClaimAsMap(realmAccessName))
			.map(r -> r.get(rolesName))
			.map(roles -> (List<String>) roles)
			.map(Collection::stream)
			.orElse(Stream.empty());
		return rolesStream
			.map(Role.Builder::new)
			.map(Role.Builder::build)
			.collect(Collectors.toList());
	}

}
