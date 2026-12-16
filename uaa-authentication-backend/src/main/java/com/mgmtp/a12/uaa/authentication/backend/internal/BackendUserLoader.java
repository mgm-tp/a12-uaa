// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.backend.internal;

import java.util.Collections;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authentication.backend.AuthenticatedUserLoader;
import com.mgmtp.a12.uaa.authorization.internal.UAADelegatedUserDetail;
import com.mgmtp.a12.uaa.authorization.internal.UAAUserDetails;

public class BackendUserLoader implements AuthenticatedUserLoader {

	private boolean grantSuperuserPrivileges;

	public BackendUserLoader(boolean grantSuperuserPrivileges) {
		this.grantSuperuserPrivileges = grantSuperuserPrivileges;
	}

	@Override
	public UserDetails loadUser(String username) {
		UAAUserDetails principal = new UAADelegatedUserDetail(new User(username, "***", Collections.emptyList()), grantSuperuserPrivileges);
		return principal;
	}

}
