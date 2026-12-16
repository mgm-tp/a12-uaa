// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.certificate.internal;

import java.io.IOException;
import java.security.cert.X509Certificate;
import java.util.List;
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

public class CertificateAuthenticationFilter extends OncePerRequestFilter {
	private static final String X509_CERTIFICATE_ATTRIBUTE = "jakarta.servlet.request.X509Certificate";

	private AuthenticationManagerResolver<HttpServletRequest> authenticationManagerResolver;
	private List<RequestMatcher> whiteListMatchers;
	private AuthenticationEntryPoint authenticationEntryPoint;
	private AuthenticationFailureHandler authenticationFailureHandler =
		(request, response, exception) -> this.authenticationEntryPoint.commence(request, response, exception);

	public CertificateAuthenticationFilter(AuthenticationManager authenticationManager, String context, List<String> whiteListUrls,
		AuthenticationEntryPoint authenticationEntryPoint) {
		this.authenticationEntryPoint = authenticationEntryPoint;
		this.whiteListMatchers = whiteListUrls.stream()
			.map(urlPattern -> PathPatternRequestMatcher.withDefaults().matcher(context + urlPattern))
			.collect(Collectors.toList());
		this.authenticationManagerResolver = (request) -> authenticationManager;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
		throws ServletException, IOException {

		X509Certificate[] certs =
			(X509Certificate[]) request.getAttribute(X509_CERTIFICATE_ATTRIBUTE);
		if (certs == null || certs.length == 0 || !isAValidUrl(request)) {
			chain.doFilter(request, response);
			return;
		}
		try {
			CertificateAuthenticationToken authenticationRequest = new CertificateAuthenticationToken(certs[0]);
			AuthenticationManager authenticationManager = this.authenticationManagerResolver.resolve(request);
			Authentication authenticationResult = authenticationManager.authenticate(authenticationRequest);

			SecurityContextHolder.getContext().setAuthentication(authenticationResult);
			chain.doFilter(request, response);
		} catch (AuthenticationException e) {
			logger.error("Invalid request processing. Clearing user from security context", e);
			SecurityContextHolder.clearContext();
			authenticationFailureHandler.onAuthenticationFailure(request, response, e);
		}
	}

	/**
	 * check request url is on white list urls or not
	 * @param request
	 * @return boolean
	 */
	private boolean isAValidUrl(HttpServletRequest request) {
		return whiteListMatchers.stream()
			.anyMatch(requestMatcher -> requestMatcher.matches(request));
	}
}
