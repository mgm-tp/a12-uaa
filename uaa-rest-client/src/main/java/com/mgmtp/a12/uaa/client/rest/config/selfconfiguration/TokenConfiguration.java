// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config.selfconfiguration;

import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;

public class TokenConfiguration {
	private String authorizationHeaderName;
	private TokenType tokenType;
	private String generatedTokenHeaderName;

	public String getAuthorizationHeaderName() {
		return authorizationHeaderName;
	}

	public void setAuthorizationHeaderName(String authorizationHeaderName) {
		this.authorizationHeaderName = authorizationHeaderName;
	}

	public TokenType getTokenType() {
		return tokenType;
	}

	public void setTokenType(TokenType tokenType) {
		this.tokenType = tokenType;
	}

	public String getGeneratedTokenHeaderName() {
		return generatedTokenHeaderName;
	}

	public void setGeneratedTokenHeaderName(String generatedTokenHeaderName) {
		this.generatedTokenHeaderName = generatedTokenHeaderName;
	}

	@Override
	public String toString() {
		return "TokenConfiguration{" +
			", authorizationHeaderName='" + authorizationHeaderName + '\'' +
			", tokenType='" + tokenType + '\'' +
			", generatedTokenHeaderName='" + generatedTokenHeaderName + '\'' +
			'}';
	}
}
