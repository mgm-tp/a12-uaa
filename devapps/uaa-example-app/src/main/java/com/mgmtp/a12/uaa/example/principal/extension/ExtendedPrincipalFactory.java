// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.principal.extension;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;

import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalFactory;
import com.mgmtp.a12.uaa.example.principal.PrincipalMetadata;

public class ExtendedPrincipalFactory implements PrincipalFactory {

	@SuppressWarnings("unchecked")
	@Override
	public <T extends AbstractExtendedPrincipal<?>> T createPrincipal(String userName, Collection<? extends GrantedAuthority> authorities) {
		return (T) createPrincipal(userName, "***", authorities, null);
	}

	@SuppressWarnings("unchecked")
	@Override
	public <T extends AbstractExtendedPrincipal<?>> T createPrincipal(String userName, String password, Collection<? extends GrantedAuthority> authorities,
		Object extendedPrincipalData) {

		ExtendedPrincipal user = new ExtendedPrincipal(userName, password, authorities, (PrincipalMetadata) extendedPrincipalData);
		return (T) user;
	}

}
