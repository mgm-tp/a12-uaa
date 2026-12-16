// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.mgmtp.a12.uaa.client.rest.auth.internal.DelegatedAuthenticationHandler;
import com.mgmtp.a12.uaa.client.rest.auth.internal.delegated.AuthorizationDataHolder;
import com.mgmtp.a12.uaa.client.rest.auth.internal.locator.RequestAuthorizationDataLocator;

/**
 * Copy credentials from incoming request into {@link AuthorizationDataHolder} used by the JAVA client
 *
 * When you use {@link DelegatedAuthenticationHandler} you might need to copy credentials. 
 *
 */
public class DelegatingAuthenticationFilter extends OncePerRequestFilter {

	private static final Logger LOGGER = LoggerFactory.getLogger(DelegatingAuthenticationFilter.class);

	private String authorizationHeaderName;
	private AntPathMatcher requestMatcher;
	private List<String> excludedContexts;

	public DelegatingAuthenticationFilter(String authorizationHeaderName, String... excludedContexts) {
		this.authorizationHeaderName = authorizationHeaderName;
		requestMatcher = createMatcher();
		this.excludedContexts = Arrays.asList(excludedContexts);
	}

	private AntPathMatcher createMatcher() {
		AntPathMatcher matcher = new AntPathMatcher();
		matcher.setTrimTokens(false);
		matcher.setCaseSensitive(false);
		return matcher;
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String requestPath = getRequestPath(request);
		boolean requestExcluded = excludedContexts.stream().anyMatch(excludedContext -> requestMatcher.match(excludedContext, requestPath));
		return requestExcluded;
	}

	private String getRequestPath(HttpServletRequest request) {
		String url = request.getServletPath();
		String pathInfo = request.getPathInfo();
		if (pathInfo != null) {
			url = StringUtils.hasLength(url) ? url + pathInfo : pathInfo;
		}
		return url;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
		RequestAuthorizationDataLocator dataLocator = new RequestAuthorizationDataLocator(authorizationHeaderName);
		AuthorizationData authorizationData = dataLocator.convert(request);
		if (authorizationData == null) {
			LOGGER.debug("Logging Request  {} : {} - no authorization header present, skipping credentials", request.getMethod(), request.getRequestURI());
			filterChain.doFilter(request, response);
			return;
		}
		AuthorizationDataStore credentialsContext = AuthorizationDataHolder.getCredentialContext();
		LOGGER.debug("Logging Request  {} : {} - setting credentials", request.getMethod(), request.getRequestURI());
		credentialsContext.setAuthorizationData(authorizationData);
		try {
			filterChain.doFilter(request, response);
		} finally {
			credentialsContext.cleanUpAuthorizationStore();
			LOGGER.debug("Logging Response : {} cleaning credentials", response.getContentType());
		}
	}
}
