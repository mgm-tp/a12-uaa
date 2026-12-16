// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.oauth2.internal;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.web.filter.GenericFilterBean;

public class Oauth2AccessDeniedFilter extends GenericFilterBean {

	private HttpSessionRequestCache requestCache = new HttpSessionRequestCache();

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain) throws IOException, ServletException {
		try {
			filterChain.doFilter(request, response);
		} catch (AccessDeniedException e) {
			requestCache.saveRequest((HttpServletRequest) request, (HttpServletResponse) response);
			HttpServletResponse httpResponse = (HttpServletResponse) response;
			httpResponse.sendError(HttpStatus.UNAUTHORIZED.value());
		}
	}
}