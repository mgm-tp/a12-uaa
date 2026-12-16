// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.security.login.internal;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Adds the {@code WWW-Authenticate: Bearer resource_metadata=...} challenge to the response,
 * then delegates the status and body to {@link UAALoginEntryPoint}. This keeps the existing UAA
 * unauthorized behavior (for every authentication type) while letting OAuth/MCP clients discover how
 * to authenticate.
 */
public class UAADiscoveryAuthenticationEntryPoint implements AuthenticationEntryPoint {

	private static final String METADATA_PATH = "/.well-known/oauth-protected-resource";

	private final UAALoginEntryPoint delegate;
	private final String realm;

	public UAADiscoveryAuthenticationEntryPoint(int unauthorizedCode, String realm) {
		this.delegate = new UAALoginEntryPoint(unauthorizedCode);
		this.realm = realm;
	}

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
		throws IOException, ServletException {
		response.setHeader(HttpHeaders.WWW_AUTHENTICATE, buildChallenge(request));
		delegate.commence(request, response, authException);
	}

	private String buildChallenge(HttpServletRequest request) {
		String metadataUrl = UriComponentsBuilder.fromUriString(request.getRequestURL().toString())
			.replacePath(request.getContextPath() + METADATA_PATH)
			.replaceQuery(null)
			.build()
			.toUriString();
		StringBuilder challenge = new StringBuilder("Bearer ");
		if (StringUtils.isNotBlank(realm)) {
			challenge.append("realm=\"").append(realm).append("\", ");
		}
		challenge.append("resource_metadata=\"").append(metadataUrl).append('"');
		return challenge.toString();
	}
}
