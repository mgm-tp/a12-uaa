// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config.properties;

import org.springframework.http.HttpMethod;

import com.mgmtp.a12.uaa.client.rest.config.common.UrlProperty;

public class LocalProperties extends BaseProperties {
	private UrlProperty loginRelative;
	private UrlProperty logoutRelative;
	private HttpMethod logoutMethod = HttpMethod.POST;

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

	public HttpMethod getLogoutMethod() {
		return logoutMethod;
	}

	public void setLogoutMethod(HttpMethod logoutMethod) {
		this.logoutMethod = logoutMethod;
	}

	@Override
	public String toString() {
		return "LocalProperties [loginRelative=" + loginRelative + ", logoutRelative=" + logoutRelative + ", logoutMethod=" + logoutMethod + "]";
	}

}
