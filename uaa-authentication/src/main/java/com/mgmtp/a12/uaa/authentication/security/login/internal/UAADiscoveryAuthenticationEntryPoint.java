/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED “AS IS” AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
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
