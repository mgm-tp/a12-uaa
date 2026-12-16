// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.internal.serialization;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.principal.PrincipalConverter;
import com.mgmtp.a12.uaa.authentication.principal.internal.UAAExternalUserDetailsImpl;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class UAAPrincipalConverter implements PrincipalConverter<UserDetails, UAAExternalUserDetailsImpl> {

	@Override
	public UAAExternalUserDetailsImpl convertPrincipal(UserDetails user) {
		return new UAAExternalUserDetailsImpl(user.getUsername(), user.getUsername());
	}
}
