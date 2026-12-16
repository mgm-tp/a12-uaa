// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.saml.internal;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import org.opensaml.saml.saml2.core.Assertion;
import org.springframework.security.core.GrantedAuthority;

import com.mgmtp.a12.uaa.authentication.principal.Role;
import com.mgmtp.a12.uaa.authentication.saml.SamlAssertionUtils;
import com.mgmtp.a12.uaa.authentication.saml.SamlGrantedAuthorityConverter;

public class UAASamlGrantedAuthorityConverter implements SamlGrantedAuthorityConverter {

	private static final String ROLE = "Role";

	@Override
	public Collection<GrantedAuthority> convert(Assertion assertion) {
		Map<String, List<Object>> attributes = SamlAssertionUtils.getAssertionAttributes(assertion);
		List<GrantedAuthority> authorities = attributes.entrySet().stream()
			.filter(entry -> entry.getKey().equals(ROLE))
			.map(entry -> entry.getValue())
			.flatMap(List::stream)
			.filter(Objects::nonNull)
			.map(object -> String.valueOf(object))
			.map(Role.Builder::new)
			.map(Role.Builder::build)
			.collect(Collectors.toList());

		return authorities;
	}

}
