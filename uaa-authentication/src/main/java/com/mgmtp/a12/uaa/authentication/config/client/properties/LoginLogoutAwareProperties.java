// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.config.client.properties;

import com.mgmtp.a12.uaa.authentication.config.common.UrlProperty;

public abstract class LoginLogoutAwareProperties {

	private UrlProperty loginRelative;
	private UrlProperty logoutRelative;

	public UrlProperty getLoginRelative() {
		return loginRelative;
	}

	public void setLoginRelative(UrlProperty loginRelative) {
		this.loginRelative = loginRelative;
	}

	public UrlProperty getLogoutRelative() {
		return logoutRelative;
	}

	public void setLogoutRelative(UrlProperty logoutRelative) {
		this.logoutRelative = logoutRelative;
	}

	@Override
	public String toString() {
		return "BaseAuthenticationProperties{" +
			"loginRelative='" + loginRelative + '\'' +
			"logoutRelative='" + logoutRelative + '\'' +
			'}';
	}
}
