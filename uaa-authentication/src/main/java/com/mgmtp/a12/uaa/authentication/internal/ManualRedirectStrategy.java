// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.internal;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.web.DefaultRedirectStrategy;

public class ManualRedirectStrategy extends DefaultRedirectStrategy {

	private HttpStatus statusCode = HttpStatus.OK;

	public ManualRedirectStrategy() {
	}

	public ManualRedirectStrategy(HttpStatus statusCode) {
		this.statusCode = statusCode;
	}

	@Override
	public void sendRedirect(HttpServletRequest request, HttpServletResponse response, String url) throws IOException {
		String redirectUrl = calculateRedirectUrl(request.getContextPath(), url);
		redirectUrl = response.encodeRedirectURL(redirectUrl);
		response.setHeader(HttpHeaders.LOCATION, redirectUrl);
		response.setStatus(this.statusCode.value());

		// Expose the Location header to JavaScript
		String existingExposeHeaders = response.getHeader(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS);
		if (existingExposeHeaders != null && !existingExposeHeaders.isEmpty()) {
			response.setHeader(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, existingExposeHeaders + ", Location");
		} else {
			response.setHeader(HttpHeaders.ACCESS_CONTROL_EXPOSE_HEADERS, "Location");
		}

		response.setStatus(this.statusCode.value());
	}
}
