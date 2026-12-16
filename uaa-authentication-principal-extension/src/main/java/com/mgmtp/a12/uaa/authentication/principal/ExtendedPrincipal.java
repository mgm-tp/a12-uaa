// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;

/**
 * Main type for principal extension module.
 *
 */
@UAAJsonSerialization
public class ExtendedPrincipal extends AbstractExtendedPrincipal<Object> {

	public ExtendedPrincipal(String username, String password, Collection<? extends GrantedAuthority> authorities) {
		super(username, password, authorities);
	}

	public ExtendedPrincipal(String username, String password, Collection<? extends GrantedAuthority> authorities, Object extendedPrincipalData) {
		super(username, password, authorities, extendedPrincipalData);
	}

}
