// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.filter;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.GenericFilterBean;

public abstract class AbstractPathFilter extends GenericFilterBean {

	private final RequestMatcher requestMatcher;

	public AbstractPathFilter(RequestMatcher requestMatcher) {
		this.requestMatcher = requestMatcher;
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain filterChain) throws IOException, ServletException {
		HttpServletRequest httpRequest = (HttpServletRequest) request;
		HttpServletResponse httpResponse = (HttpServletResponse) response;

		if (shouldNotFilter(httpRequest)) {
			filterChain.doFilter(request, response);
		} else {
			doFilterInternal(httpRequest, httpResponse, filterChain);
		}

	}

	protected abstract void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
		throws ServletException, IOException;

	protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
		return !requestMatcher.matches(request);
	}

}
