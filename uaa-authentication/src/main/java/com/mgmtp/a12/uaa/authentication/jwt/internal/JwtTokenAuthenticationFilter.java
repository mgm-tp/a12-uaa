// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal;

import java.io.IOException;
import java.util.Optional;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationManagerResolver;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import com.mgmtp.a12.uaa.authentication.internal.AuthenticationTokenLocator;

public class JwtTokenAuthenticationFilter extends OncePerRequestFilter {

	private final AuthenticationManagerResolver<HttpServletRequest> authenticationManagerResolver;
	private AuthenticationTokenLocator jwtTokenLocator;
	private AuthenticationEntryPoint authenticationEntryPoint;
	private AuthenticationFailureHandler authenticationFailureHandler =
		(request, response, exception) -> this.authenticationEntryPoint.commence(request, response, exception);

	public JwtTokenAuthenticationFilter(AuthenticationTokenLocator jwtTokenLocator, AuthenticationManager authenticationManager,
		AuthenticationEntryPoint authenticationEntryPoint) {
		this.jwtTokenLocator = jwtTokenLocator;
		this.authenticationEntryPoint = authenticationEntryPoint;
		this.authenticationManagerResolver = (request) -> authenticationManager;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
		throws ServletException, IOException {

		Optional<String> token = jwtTokenLocator.locateToken(request);
		if (token.isEmpty()) {
			chain.doFilter(request, response);
			return;
		}

		JwtAuthenticationToken authenticationRequest = new JwtAuthenticationToken(token.get());
		try {
			AuthenticationManager authenticationManager = this.authenticationManagerResolver.resolve(request);
			Authentication authenticationResult = authenticationManager.authenticate(authenticationRequest);

			SecurityContextHolder.getContext().setAuthentication(authenticationResult);
			chain.doFilter(request, response);

		} catch (AuthenticationException e) {
			logger.debug("Invalid token or request processing. Clearing user from security context", e);
			// In case of failure. Make sure it's clear; so guarantee user won't be authenticated
			SecurityContextHolder.clearContext();
			authenticationFailureHandler.onAuthenticationFailure(request, response, e);
		}
	}
}
