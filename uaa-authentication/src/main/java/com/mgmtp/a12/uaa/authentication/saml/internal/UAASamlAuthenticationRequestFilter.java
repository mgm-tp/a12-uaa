// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher.MatchResult;
import org.springframework.web.filter.OncePerRequestFilter;

import com.mgmtp.a12.uaa.authentication.internal.RedirectSupport;

public class UAASamlAuthenticationRequestFilter extends OncePerRequestFilter {

	private RequestMatcher authenticateMatcher;

	private RedirectSupport loginRedirectSupport;

	public UAASamlAuthenticationRequestFilter(String context, RedirectSupport loginRedirectSupport) {
		this.authenticateMatcher = PathPatternRequestMatcher.withDefaults().matcher(context + "/saml2/authenticate/*");
		this.loginRedirectSupport = loginRedirectSupport;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		MatchResult matcher = authenticateMatcher.matcher(request);
		if (matcher.isMatch()) {
			loginRedirectSupport.addCookies(request, response);
		}
		filterChain.doFilter(request, response);
	}

}
