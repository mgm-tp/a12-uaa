// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.log.internal;

import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.MDC;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Add context to Slf4j MDC before further processing and remove it after.
 */
public class LoggingFilter extends OncePerRequestFilter {

	private static final String MDC_USER = "user";

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		Object principal = Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
			.map(Authentication::getPrincipal)
			.orElse("N/A");
		String username = resolveUsername(principal);

		MDC.put(MDC_USER, username);
		try {
			filterChain.doFilter(request, response);
		} finally {
			MDC.remove(MDC_USER);
		}
	}

	private String resolveUsername(Object principal) {
		return principal instanceof UserDetails ud ?
			ud.getUsername() :
			Objects.toString(principal);
	}
}
