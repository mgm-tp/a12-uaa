// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.security.internal;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties.HeaderConfiguration;

public class UAAHeaderFilter extends OncePerRequestFilter {

	private static final String HEADER_NAME_CONTENT_TYPE = "X-Content-Type-Options";
	private static final String HEADER_NAME_FRAME_OPTIONS = "X-Frame-Options";
	private static final String HEADER_NAME_CSP = "Content-Security-Policy";
	private static final String HEADER_CSP_PREFIX = "frame-ancestors ";
	private HeaderConfiguration headerConfiguration;

	public UAAHeaderFilter(HeaderConfiguration headerConfiguration) {
		this.headerConfiguration = headerConfiguration;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		try {
			filterChain.doFilter(request, response);
		} finally {
			generateHeaders(response);
		}
	}

	private void generateHeaders(HttpServletResponse response) {
		response.addHeader(HEADER_NAME_CONTENT_TYPE, headerConfiguration.getxContentType());
		if (StringUtils.isNotBlank(headerConfiguration.getxFrameOptions())) {
			response.addHeader(HEADER_NAME_FRAME_OPTIONS, headerConfiguration.getxFrameOptions());
		} else if (headerConfiguration.getContentSecurityPolicySources() != null) {
			response.addHeader(HEADER_NAME_CSP,
				"%s %s".formatted(HEADER_CSP_PREFIX, StringUtils.join(headerConfiguration.getContentSecurityPolicySources(), StringUtils.SPACE)));
		}
	}
}
