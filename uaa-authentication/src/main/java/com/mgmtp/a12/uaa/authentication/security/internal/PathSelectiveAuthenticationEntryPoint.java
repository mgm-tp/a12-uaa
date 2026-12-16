// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.security.internal;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

/**
 * Entry point that picks one of two entry points based on the request path. Requests whose path
 * matches the configured patterns are sent to the matched entry point; all others go to the
 * fallback. This lets OAuth discovery (the bearer challenge and the metadata pointer) be turned on
 * for selected endpoint surfaces only, while the rest of the application keeps its normal
 * unauthorized response.
 */
public final class PathSelectiveAuthenticationEntryPoint implements AuthenticationEntryPoint {

	private final RequestMatcher matcher;
	private final AuthenticationEntryPoint matched;
	private final AuthenticationEntryPoint fallback;

	public PathSelectiveAuthenticationEntryPoint(RequestMatcher matcher, AuthenticationEntryPoint matched,
			AuthenticationEntryPoint fallback) {
		this.matcher = matcher;
		this.matched = matched;
		this.fallback = fallback;
	}

	@Override
	public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException)
		throws IOException, ServletException {
		AuthenticationEntryPoint target = matcher.matches(request) ? matched : fallback;
		target.commence(request, response, authException);
	}

	/**
	 * Builds a matcher that accepts a request when its path matches any of the given patterns.
	 * Patterns are written relative to the UAA context path, for example {@code /mcp/**}. The context
	 * path is prepended here because the request path the matcher sees includes it, the same way the
	 * secured contexts and permit-all URLs are built.
	 */
	public static RequestMatcher pathMatcher(String contextPath, List<String> patterns) {
		String prefix = contextPath == null ? "" : contextPath;
		List<RequestMatcher> matchers = patterns.stream()
			.map(pattern -> (RequestMatcher) PathPatternRequestMatcher.withDefaults().matcher(prefix + pattern))
			.toList();
		return new OrRequestMatcher(matchers);
	}
}
