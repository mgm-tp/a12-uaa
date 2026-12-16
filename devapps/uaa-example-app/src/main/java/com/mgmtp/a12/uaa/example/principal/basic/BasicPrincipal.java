// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.principal.basic;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;

import com.mgmtp.a12.uaa.authentication.principal.UAAJsonSerialization;
import com.mgmtp.a12.uaa.authentication.principal.UAAPrincipal;

@UAAJsonSerialization
public class BasicPrincipal extends UAAPrincipal<Object> {

	public BasicPrincipal(String username, String password, Collection<? extends GrantedAuthority> authorities, Object extendedData) {
		super(username, password, authorities, extendedData);
	}
}
