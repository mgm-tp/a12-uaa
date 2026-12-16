// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.security.login.internal;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;

public class UAALoginEntryPoint implements AuthenticationEntryPoint {

	private int unauthorizedCode;

	public UAALoginEntryPoint(int unauthorizedCode) {
		this.unauthorizedCode = unauthorizedCode;
	}

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
		response.setStatus(unauthorizedCode);
		response.getWriter()
			.print("{\"status\": %s,\n\"error\":\"%s\"\n}".formatted(unauthorizedCode, HttpStatus.UNAUTHORIZED.getReasonPhrase()));
	}

}
