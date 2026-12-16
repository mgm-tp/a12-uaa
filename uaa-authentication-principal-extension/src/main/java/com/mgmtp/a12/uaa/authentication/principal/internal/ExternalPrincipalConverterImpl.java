// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.internal;

import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;

import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.AccessRight;
import com.mgmtp.a12.uaa.authentication.principal.ExternalPrincipalImpl;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalConverter;
import com.mgmtp.a12.uaa.authentication.principal.Role;

public class ExternalPrincipalConverterImpl implements PrincipalConverter<AbstractExtendedPrincipal<?>, ExternalPrincipalImpl> {

	@Override
	public ExternalPrincipalImpl convertPrincipal(AbstractExtendedPrincipal<?> userDetails) {

		ExternalPrincipalImpl convertedUser = new ExternalPrincipalImpl.Builder(userDetails.getUsername())
			.withDisplayName(userDetails.getUsername())
			.withAccountNonExpired(userDetails.isAccountNonExpired())
			.withAccountNonLocked(userDetails.isAccountNonLocked())
			.withCredentialsNonExpired(userDetails.isCredentialsNonExpired())
			.withEmail(userDetails.getEmail())
			.withEnabled(userDetails.isEnabled())
			.withFirstName(userDetails.getFirstname())
			.withLastName(userDetails.getLastname())
			.withAdditionalProperties(userDetails.getAdditionalProperties())
			.build();

		userDetails.getAuthorities().forEach(r -> convertedUser.addRole(convertRole(r)));
		return convertedUser;
	}

	private Role convertRole(GrantedAuthority originalAuthority) {
		Role.Builder roleBuilder = new Role.Builder(originalAuthority.getAuthority());
		if (originalAuthority instanceof Role originalRole) {
			roleBuilder.withDescription(originalRole.getDescription());
			Set<AccessRight> convertedAccessRights = originalRole.getAccessRights().stream()
				.map(this::convert)
				.collect(Collectors.toSet());
			roleBuilder.withAccessRights(convertedAccessRights);
		}
		return roleBuilder.build();
	}

	private AccessRight convert(AccessRight originalAccessRight) {
		return new AccessRight.Builder(originalAccessRight.getName())
			.withDescription(originalAccessRight.getDescription())
			.build();
	}
}