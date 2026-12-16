// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.ssr.principal;

import java.util.Collection;
import java.util.Map;

import org.springframework.security.core.GrantedAuthority;

import com.mgmtp.a12.uaa.authentication.principal.UAAPrincipal;

public class ExtendedPrincipal extends UAAPrincipal<Object> {

	public ExtendedPrincipal(String username, String password, Collection<? extends GrantedAuthority> authorities, Object extendedUserData) {
		super(username, password, authorities, extendedUserData);
	}
	private Map<String, String> departmentActions;

	public Map<String, String> getDepartmentActions() {
		return departmentActions;
	}

	public void setDepartmentActions(Map<String, String> departmentActions) {
		this.departmentActions = departmentActions;
	}

}
