// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.oauth.client.internal;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;

import com.mgmtp.a12.uaa.authentication.oauth.client.UaaOauth2ClientAuthenticationToken;
import com.mgmtp.a12.uaa.authentication.oauth.client.UaaOauth2ClientConverter;

public class CustomOauth2ClientSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

	UaaOauth2ClientConverter uaaAuthorizationRoleConverter;

	public CustomOauth2ClientSuccessHandler(UaaOauth2ClientConverter converter) {
		this.uaaAuthorizationRoleConverter = converter;
	}

	@Override public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication)
		throws IOException, ServletException {
		if (authentication != null && authentication instanceof OAuth2AuthenticationToken token) {
			UaaOauth2ClientAuthenticationToken convert = uaaAuthorizationRoleConverter.convert(token);
			SecurityContextHolder.getContext().setAuthentication(convert);
		}
		super.onAuthenticationSuccess(request, response, authentication);
	}
}
