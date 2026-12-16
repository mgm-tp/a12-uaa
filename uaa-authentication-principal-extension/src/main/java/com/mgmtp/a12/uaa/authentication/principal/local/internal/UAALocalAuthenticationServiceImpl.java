// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.local.internal;

import jakarta.inject.Inject;

import org.springframework.security.authentication.BadCredentialsException;

import com.mgmtp.a12.uaa.authentication.local.LocalAuthenticationService;
import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.user.LocalUser;
import com.mgmtp.a12.uaa.authentication.user.LocalUserManager;

public class UAALocalAuthenticationServiceImpl implements LocalAuthenticationService<AbstractExtendedPrincipal<?>> {

	@Inject
	private LocalUserManager localUserManager;

	@Override
	public AbstractExtendedPrincipal<?> authenticate(String userName, String rawPassword) {
		LocalUser localUser = localUserManager.findLocalUser(userName);
		if (!localUser.getPassword().equals(rawPassword)) {
			throw new BadCredentialsException("Invalid credentials for %s".formatted(userName));
		}
		return localUserManager.createPrincipal(userName);
	}

}