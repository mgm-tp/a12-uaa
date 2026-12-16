// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.token.internal;

import java.util.Arrays;
import java.util.Optional;

public enum TokenType {
	UAABEARER("UAABearer"),
	BEARER("Bearer"),
	API_KEY("APIKey"),
	DELEGATED("");

	private String typeName;

	private TokenType(String headerName) {
		this.typeName = headerName;
	}

	public String getTypeName() {
		return typeName;
	}

	public static Optional<TokenType> fromTypeName(String typeName) {
		return Arrays.asList(TokenType.values()).stream()
			.filter(type -> type.getTypeName().equals(typeName))
			.findFirst();
	}
}
