// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal;

import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authentication.principal.UAAJsonSerialization;

@UAAJsonSerialization
public class UserWrapper {

	private UserDetails user;
	private Integer random;

	public UserDetails getUser() {
		return user;
	}

	public void setUser(UserDetails user) {
		this.user = user;
	}

	public Integer getRandom() {
		return random;
	}

	public void setRandom(Integer random) {
		this.random = random;
	}

}
