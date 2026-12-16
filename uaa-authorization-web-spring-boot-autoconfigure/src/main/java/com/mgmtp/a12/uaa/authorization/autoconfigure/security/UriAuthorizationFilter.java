// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.autoconfigure.security;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.filter.OncePerRequestFilter;

import com.mgmtp.a12.uaa.authorization.AuthorizationService;

public class UriAuthorizationFilter extends OncePerRequestFilter {
	private final AuthorizationService authorizationService;
	private String scopeName = "RelativePath";

	public UriAuthorizationFilter(AuthorizationService authorizationService, String scopeName) {
		this.authorizationService = authorizationService;
		this.scopeName = scopeName;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		if (!isPassed(request)) {
			response.setStatus(HttpServletResponse.SC_FORBIDDEN);
			return;
		}
		filterChain.doFilter(request, response);
	}

	private boolean isPassed(HttpServletRequest request) {
		try {
			return authorizationService.checkPermissions(request, scopeName).isPassed();
		} catch (AccessDeniedException ex) {
			return false;
		}
	}
}
