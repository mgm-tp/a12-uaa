// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.internal;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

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
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import com.mgmtp.a12.uaa.authentication.internal.AuthenticationTokenLocator;

public class PatAuthenticationFilter extends OncePerRequestFilter {

	private final AuthenticationTokenLocator authenticationTokenLocator;
	private final AuthenticationManagerResolver<HttpServletRequest> authenticationManagerResolver;
	private final List<RequestMatcher> whiteListMatchers;
	private final AuthenticationFailureHandler authenticationFailureHandler;

	public PatAuthenticationFilter(AuthenticationTokenLocator authenticationTokenLocator, String context,
			List<String> whiteListUrls, AuthenticationManager authenticationManager,
			AuthenticationEntryPoint authenticationEntryPoint) {
		this.authenticationTokenLocator = authenticationTokenLocator;
		this.whiteListMatchers = whiteListUrls.stream()
				.map(urlPattern -> PathPatternRequestMatcher.withDefaults().matcher(context + urlPattern))
				.collect(Collectors.toList());
		this.authenticationManagerResolver = (request) -> authenticationManager;
		this.authenticationFailureHandler =
				(request, response, exception) -> authenticationEntryPoint.commence(request, response, exception);
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
			throws ServletException, IOException {

		Optional<String> token = authenticationTokenLocator.locateToken(request);
		if (token.isEmpty() || !isWhiteListedUrl(request)) {
			chain.doFilter(request, response);
			return;
		}

		try {
			PatAuthenticationToken authRequest = new PatAuthenticationToken(token.get().trim());
			AuthenticationManager authenticationManager = authenticationManagerResolver.resolve(request);
			Authentication authResult = authenticationManager.authenticate(authRequest);
			SecurityContextHolder.getContext().setAuthentication(authResult);
			chain.doFilter(request, response);
		} catch (AuthenticationException e) {
			logger.error("PAT authentication failed. Clearing security context.", e);
			SecurityContextHolder.clearContext();
			authenticationFailureHandler.onAuthenticationFailure(request, response, e);
		}
	}

	private boolean isWhiteListedUrl(HttpServletRequest request) {
		return whiteListMatchers.stream().anyMatch(m -> m.matches(request));
	}
}
