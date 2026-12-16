// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.internal;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;

import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.ExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalFactory;

public class UAAPrincipalFactory implements PrincipalFactory {

	@Override
	public <T extends AbstractExtendedPrincipal<?>> T createPrincipal(String userName, Collection<? extends GrantedAuthority> authorities) {
		ExtendedPrincipal user = createPrincipal(userName, "***", authorities, null);
		return (T) user;
	}

	@Override
	public <T extends AbstractExtendedPrincipal<?>> T createPrincipal(String userName, String password, Collection<? extends GrantedAuthority> authorities,
		Object extendedPrincipalData) {
		ExtendedPrincipal user = new ExtendedPrincipal(userName, password, authorities, extendedPrincipalData);
		return (T) user;
	}

}
