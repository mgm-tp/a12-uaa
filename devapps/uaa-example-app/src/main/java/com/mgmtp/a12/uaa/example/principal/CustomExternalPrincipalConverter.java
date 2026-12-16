// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.principal;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.principal.ExternalPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalConverter;

@Component
public class CustomExternalPrincipalConverter implements PrincipalConverter<UserDetails, ExternalPrincipal> {

	@Override
	public ExternalPrincipal convertPrincipal(UserDetails user) {
		CustomExternalPrincipal customExternalPrincipal =
			new CustomExternalPrincipal(user);
		customExternalPrincipal.setCustomData("here is custom data");
		return customExternalPrincipal;
	}
}
