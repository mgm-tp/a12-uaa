// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.anonymous.internal;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authentication.anonymous.AnonymousPrincipalAdapter;
import com.mgmtp.a12.uaa.authentication.principal.UAAPrincipal;

public class PlainAnonymousPrincipalAdapter implements AnonymousPrincipalAdapter {

	@Override
	public UserDetails createPrincipal(Collection<? extends GrantedAuthority> authorities) {
		return new UAAPrincipal<>(USERNAME_ANONYMOUS, "***", authorities);
	}
}
