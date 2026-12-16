// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.saml2.provider.service.authentication.logout.Saml2LogoutRequest;
import org.springframework.security.saml2.provider.service.web.authentication.logout.Saml2LogoutRequestResolver;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

import com.mgmtp.a12.uaa.authentication.jwt.internal.JWTLogoutSuccessHandler;

/**
 * The filter is used in initial logout request.
 * In case that logout request is SAML which is detected by principal type: {@link com.mgmtp.a12.uaa.authentication.saml.SamlPrincipal}
 * Then generates SAML logout request to IDP.
 *
 */
public class SamlDelegatedLogoutSuccessHandler implements LogoutSuccessHandler {

	private Saml2LogoutRequestResolver logoutRequestResolver;
	private JWTLogoutSuccessHandler jwtLogoutSuccessHandler;
	private LogoutSuccessHandler delegate;

	public SamlDelegatedLogoutSuccessHandler(Saml2LogoutRequestResolver logoutRequestResolver, JWTLogoutSuccessHandler jwtLogoutSuccessHandler,
		LogoutSuccessHandler delegate) {
		this.logoutRequestResolver = logoutRequestResolver;
		this.jwtLogoutSuccessHandler = jwtLogoutSuccessHandler;
		this.delegate = delegate;
	}

	@Override
	public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
		Saml2LogoutRequest logoutRequest = this.logoutRequestResolver.resolve(request, authentication);
		if (logoutRequest == null) {
			//not SAML logout
			jwtLogoutSuccessHandler.onLogoutSuccess(request, response, authentication);
		} else {
			delegate.onLogoutSuccess(request, response, authentication);
		}

	}

}
