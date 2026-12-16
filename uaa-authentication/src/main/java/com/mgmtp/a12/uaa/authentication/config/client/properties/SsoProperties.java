// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.config.client.properties;

public class SsoProperties {
	private String usernameXpath = "//input[@name='username']";
	private String passwordXpath = "//input[@name='password']";
	private String loginButtonXpath = "//button[@name='login']";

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
		return "SsoProperties{" +
			"usernameXpath='" + usernameXpath + '\'' +
			", passwordXpath='" + passwordXpath + '\'' +
			", loginButtonXpath='" + loginButtonXpath + '\'' +
			'}';
	}
}
