// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

import com.mgmtp.a12.uaa.authentication.internal.RedirectSupport;

public class JWTLogoutSuccessHandler implements LogoutSuccessHandler {

	private RedirectSupport logoutRedirectSupport;
	private RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();

	public JWTLogoutSuccessHandler(RedirectSupport redirectSupport) {
		this.logoutRedirectSupport = redirectSupport;
	}

	@Override
	public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
		logoutRedirectSupport.performSuccessRedirect(redirectStrategy, request, response, null);
	}

}
