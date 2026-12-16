// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.backend;

import jakarta.inject.Inject;

import org.springframework.context.annotation.Profile;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.backend.AuthenticatedUserLoader;
import com.mgmtp.a12.uaa.authentication.user.LocalUserManager;

@Component
@Profile("principal & uaa_backend")
public class CustomBackendUserLoader implements AuthenticatedUserLoader {

	@Inject
	private LocalUserManager localUserManager;

	@Override
	public UserDetails loadUser(String username) {
		return localUserManager.createPrincipal(username);
	}

}
