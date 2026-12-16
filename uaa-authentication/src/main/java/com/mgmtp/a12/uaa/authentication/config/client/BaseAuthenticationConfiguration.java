// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.config.client;

import org.springframework.http.HttpMethod;

import com.mgmtp.a12.uaa.authentication.internal.TokenType;

public abstract class BaseAuthenticationConfiguration {
	private String loginRelativeUrl;
	private String logoutRelativeUrl;
	private String logoutMethod = HttpMethod.POST.name();
	private TokenType tokenType;

	public String getLoginRelativeUrl() {
		return loginRelativeUrl;
	}

	public void setLoginRelativeUrl(String loginRelativeUrl) {
		this.loginRelativeUrl = loginRelativeUrl;
	}

	public String getLogoutRelativeUrl() {
		return logoutRelativeUrl;
	}

	public void setLogoutRelativeUrl(String logoutRelativeUrl) {
		this.logoutRelativeUrl = logoutRelativeUrl;
	}

	public String getLogoutMethod() {
		return logoutMethod;
	}

	public void setLogoutMethod(HttpMethod logoutMethod) {
		this.logoutMethod = logoutMethod.name();
	}

	public TokenType getTokenType() {
		return tokenType;
	}

	public void setTokenType(TokenType tokenType) {
		this.tokenType = tokenType;
	}

	@Override
	public String toString() {
		return "BaseAuthenticationConfiguration{" +
			"loginRelativeUrl='" + loginRelativeUrl + '\'' +
			", logoutRelativeUrl='" + logoutRelativeUrl + '\'' +
			", tokenType='" + tokenType + '\'' +
			'}';
	}
}
