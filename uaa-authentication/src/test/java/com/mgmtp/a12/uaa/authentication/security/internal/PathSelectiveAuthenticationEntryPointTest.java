// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.security.internal;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.RequestMatcher;

class PathSelectiveAuthenticationEntryPointTest {

	@Test
	void matchingPathGoesToTheMatchedEntryPoint() throws Exception {
		RecordingEntryPoint matched = new RecordingEntryPoint();
		RecordingEntryPoint fallback = new RecordingEntryPoint();
		PathSelectiveAuthenticationEntryPoint entryPoint = new PathSelectiveAuthenticationEntryPoint(
			PathSelectiveAuthenticationEntryPoint.pathMatcher("", List.of("/mcp/**")), matched, fallback);

		commence(entryPoint, "/mcp/stream");

		Assertions.assertTrue(matched.called);
		Assertions.assertFalse(fallback.called);
	}

	@Test
	void nonMatchingPathGoesToTheFallback() throws Exception {
		RecordingEntryPoint matched = new RecordingEntryPoint();
		RecordingEntryPoint fallback = new RecordingEntryPoint();
		PathSelectiveAuthenticationEntryPoint entryPoint = new PathSelectiveAuthenticationEntryPoint(
			PathSelectiveAuthenticationEntryPoint.pathMatcher("", List.of("/mcp/**")), matched, fallback);

		commence(entryPoint, "/api/companies");

		Assertions.assertFalse(matched.called);
		Assertions.assertTrue(fallback.called);
	}

	@Test
	void matcherAcceptsAnyOfSeveralPatterns() {
		RequestMatcher matcher = PathSelectiveAuthenticationEntryPoint.pathMatcher("", List.of("/mcp/**", "/a2a/**"));
		Assertions.assertTrue(matcher.matches(new MockHttpServletRequest("GET", "/mcp/stream")));
		Assertions.assertTrue(matcher.matches(new MockHttpServletRequest("GET", "/a2a/send")));
		Assertions.assertFalse(matcher.matches(new MockHttpServletRequest("GET", "/api/companies")));
	}

	@Test
	void matcherPrependsTheContextPath() {
		RequestMatcher matcher = PathSelectiveAuthenticationEntryPoint.pathMatcher("/api", List.of("/mcp/**"));
		Assertions.assertTrue(matcher.matches(new MockHttpServletRequest("GET", "/api/mcp/stream")));
		// the pattern without the context path must not match
		Assertions.assertFalse(matcher.matches(new MockHttpServletRequest("GET", "/mcp/stream")));
	}

	private void commence(AuthenticationEntryPoint entryPoint, String uri) throws Exception {
		entryPoint.commence(new MockHttpServletRequest("GET", uri), new MockHttpServletResponse(),
			new BadCredentialsException("no token"));
	}

	private static final class RecordingEntryPoint implements AuthenticationEntryPoint {
		private boolean called;

		@Override
		public void commence(jakarta.servlet.http.HttpServletRequest request,
				jakarta.servlet.http.HttpServletResponse response,
				org.springframework.security.core.AuthenticationException authException) {
			this.called = true;
		}
	}
}
