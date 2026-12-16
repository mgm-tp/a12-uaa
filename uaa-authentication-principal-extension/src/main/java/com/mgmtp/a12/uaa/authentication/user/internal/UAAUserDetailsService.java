// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.user.internal;

import jakarta.inject.Inject;

import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.user.LocalUserManager;

public class UAAUserDetailsService implements UserDetailsService {

	@Inject
	private LocalUserManager localUserManager;

	@Override
	public AbstractExtendedPrincipal<?> loadUserByUsername(String username) throws UsernameNotFoundException {
		return localUserManager.createPrincipal(username);
	}
}
