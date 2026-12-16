// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config.selfconfiguration;

public class SsoConfiguration {

	private String usernameXpath;
	private String passwordXpath;
	private String loginButtonXpath;

	public String getUsernameXpath() {
		return usernameXpath;
	}

	public void setUsernameXpath(String usernameXpath) {
		this.usernameXpath = usernameXpath;
	}

	public String getPasswordXpath() {
		return passwordXpath;
	}

	public void setPasswordXpath(String passwordXpath) {
		this.passwordXpath = passwordXpath;
	}

	public String getLoginButtonXpath() {
		return loginButtonXpath;
	}

	public void setLoginButtonXpath(String loginButtonXpath) {
		this.loginButtonXpath = loginButtonXpath;
	}

	@Override
	public String toString() {
		return "SsoConfiguration [usernameXpath=" + usernameXpath + ", passwordXpath=" + passwordXpath + ", loginButtonXpath=" + loginButtonXpath
			+ "]";
	}

}
