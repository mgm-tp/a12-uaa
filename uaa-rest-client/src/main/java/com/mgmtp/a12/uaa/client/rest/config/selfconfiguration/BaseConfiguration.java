// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config.selfconfiguration;

import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;

public abstract class BaseConfiguration {
	private TokenType tokenType;

	public TokenType getTokenType() {
		return tokenType;
	}

	public void setTokenType(TokenType tokenType) {
		this.tokenType = tokenType;
	}

	@Override
	public String toString() {
		return "BaseConfiguration{" +
			"tokenType=" + tokenType +
			'}';
	}
}
