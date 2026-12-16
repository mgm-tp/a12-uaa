// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.internal;

import java.util.Optional;

import jakarta.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;

public class HeaderAuthenticationTokenLocator implements AuthenticationTokenLocator {

	private final String TOKEN_PARAM_NAME = "token";

	private String headerName;
	private TokenType tokenType;

	public HeaderAuthenticationTokenLocator(String headerName, TokenType tokenType) {
		this.headerName = headerName;
		this.tokenType = tokenType;
	}

	@Override
	public Optional<String> locateToken(HttpServletRequest request) {
		String authHeader = request.getHeader(headerName);

		if (StringUtils.isEmpty(authHeader)) {
			return loadTokenFromFormData(request);
		}

		if (!StringUtils.startsWithIgnoreCase(authHeader, tokenType.name())) {
			return Optional.empty();
		}
		// only the leading type is removed. Replacing every occurrence would corrupt any token whose own value contains
		// the type name — a personal access token starts with its own prefix, so "PAT uaapat_id_secret" used to arrive as
		// "uaa_id_secret".
		String token = StringUtils.trim(StringUtils.removeStartIgnoreCase(authHeader, tokenType.name()));
		return Optional.of(token);
	}

	private Optional<String> loadTokenFromFormData(HttpServletRequest request) {
		String token = request.getParameter(TOKEN_PARAM_NAME);
		return StringUtils.isEmpty(token) ? Optional.empty() : Optional.of(token);
	}
}
