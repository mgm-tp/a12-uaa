// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.anonymous;

import java.util.Collection;

import jakarta.inject.Inject;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authentication.anonymous.AnonymousPrincipalAdapter;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalProcessor;

public class AnonymousPrincipalAdapterWithAccessRights implements AnonymousPrincipalAdapter {

	@Inject
	private PrincipalProcessor principalProcessor;

	@Override
	public UserDetails createPrincipal(Collection<? extends GrantedAuthority> authorities) {
		return principalProcessor.createPrincipal(USERNAME_ANONYMOUS, authorities, USERNAME_ANONYMOUS);
	}
}
