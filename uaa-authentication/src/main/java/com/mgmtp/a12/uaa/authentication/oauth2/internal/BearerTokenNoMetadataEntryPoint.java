// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.oauth2.internal;

import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.server.resource.BearerTokenError;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.util.StringUtils;

/**
 * Builds the {@code WWW-Authenticate: Bearer} response for a request that carried an invalid token,
 * following RFC 6750 (error, error_description, error_uri and scope) with the status taken from the
 * bearer-token error.
 *
 * <p>Spring Security's own bearer-token entry point always appends a {@code resource_metadata} pointer
 * to this response. That pointer only makes sense when OAuth discovery is enabled, so this entry point
 * leaves it out and is installed while discovery is disabled. The result matches the response UAA
 * returned before the Spring Security upgrade that introduced the pointer.
 */
final class BearerTokenNoMetadataEntryPoint implements AuthenticationEntryPoint {

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException authException) {
		HttpStatus status = HttpStatus.UNAUTHORIZED;
		Map<String, String> parameters = new LinkedHashMap<>();
		if (authException instanceof OAuth2AuthenticationException oauth2Exception) {
			OAuth2Error error = oauth2Exception.getError();
			parameters.put("error", error.getErrorCode());
			if (StringUtils.hasText(error.getDescription())) {
				parameters.put("error_description", error.getDescription());
			}
			if (StringUtils.hasText(error.getUri())) {
				parameters.put("error_uri", error.getUri());
			}
			if (error instanceof BearerTokenError bearerTokenError) {
				if (StringUtils.hasText(bearerTokenError.getScope())) {
					parameters.put("scope", bearerTokenError.getScope());
				}
				status = bearerTokenError.getHttpStatus();
			}
		}
		response.addHeader(HttpHeaders.WWW_AUTHENTICATE, computeWwwAuthenticateHeaderValue(parameters));
		response.setStatus(status.value());
	}

	private static String computeWwwAuthenticateHeaderValue(Map<String, String> parameters) {
		StringBuilder header = new StringBuilder("Bearer");
		if (!parameters.isEmpty()) {
			header.append(" ");
			int i = 0;
			for (Map.Entry<String, String> entry : parameters.entrySet()) {
				header.append(entry.getKey()).append("=\"").append(entry.getValue()).append("\"");
				if (i != parameters.size() - 1) {
					header.append(", ");
				}
				i++;
			}
		}
		return header.toString();
	}

}
