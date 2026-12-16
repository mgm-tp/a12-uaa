// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.oauth.client.internal;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpMethod;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import com.mgmtp.a12.uaa.authentication.filter.AbstractPathFilter;
import com.mgmtp.a12.uaa.authentication.oauth.client.UaaOauth2ClientAuthenticationToken;

public class ReverseLogoutOauth2AuthenticationTokenFilter extends AbstractPathFilter {

	private static final String URL_LOGOUT = "/logout";

	public ReverseLogoutOauth2AuthenticationTokenFilter() {
		super(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.GET, URL_LOGOUT));
	}

	@Override protected void doFilterInternal(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, FilterChain filterChain)
		throws ServletException, IOException {
		UaaOauth2ClientAuthenticationToken authenticationToken = (UaaOauth2ClientAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
		if (authenticationToken != null) {
			OAuth2AuthenticationToken oAuth2AuthenticationTokenBack = new OAuth2AuthenticationToken(
				authenticationToken.getoAuth2UserPrincipal(),
				authenticationToken.getAuthorities(),
				authenticationToken.getAuthorizedClientRegistrationId()
			);
			oAuth2AuthenticationTokenBack.setAuthenticated(true);
			oAuth2AuthenticationTokenBack.setDetails(authenticationToken.getDetails());
			SecurityContextHolder.getContext().setAuthentication(oAuth2AuthenticationTokenBack);
		}
		filterChain.doFilter(httpServletRequest, httpServletResponse);
	}
}
