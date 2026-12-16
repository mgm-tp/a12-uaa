// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal;

import java.util.Optional;

import jakarta.inject.Inject;

import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authentication.jwt.JwtTokenData;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalAdapter;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalCreator;

public class JwtTokenPrincipalCreator implements PrincipalCreator<UserDetails> {

	@Inject
	private PrincipalAdapter<?> principalFactory;

	@Override
	public UserDetails createPrincipal(JwtTokenData tokenData) {
		return Optional.ofNullable(tokenData.getPrincipal())
			.orElseGet(() -> principalFactory.createPrincipal(tokenData.getUsername(), tokenData.getAuthorities()));
	}
}
