// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;

import com.mgmtp.a12.uaa.authentication.internal.AuthenticationTokenLocator;
import com.mgmtp.a12.uaa.authentication.internal.RedirectSupport;
import com.mgmtp.a12.uaa.authentication.jwt.JwtTokenStorage;

public class JwtTokenLogoutHandler implements LogoutHandler {

	private static final Logger LOGGER = LoggerFactory.getLogger(JwtTokenLogoutHandler.class);

	private AuthenticationTokenLocator tokenLocator;
	private JwtTokenStorage tokenStorage;
	private RedirectSupport redirectSupport;

	public JwtTokenLogoutHandler(AuthenticationTokenLocator tokenLocator, JwtTokenStorage tokenStorage, RedirectSupport redirectSupport) {
		this.tokenLocator = tokenLocator;
		this.tokenStorage = tokenStorage;
		this.redirectSupport = redirectSupport;
	}

	@Override
	public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
		String token = locateToken(request, response);
		storeToken(token, authentication);
		redirectSupport.addCookies(request, response);
	}

	private void storeToken(String token, Authentication authentication) {
		tokenStorage.storeToken(token);
		LOGGER.info("JWT token invalidated due to logout of [{}] in the token storage [{}].",
			authentication == null ? null : authentication.getName(), tokenStorage.getClass().getName());
	}

	private String locateToken(HttpServletRequest request, HttpServletResponse response) {
		return tokenLocator
			.locateToken(request)
			.orElseThrow(() -> {
				LOGGER.warn("No JWT token found by the token locator [{}] for the logout request [{} {}]",
					tokenLocator.getClass().getName(), request.getMethod(), request.getRequestURI());
				return new AccessDeniedException("No JWT token found in the request or SAML storage");
			});
	}

}
