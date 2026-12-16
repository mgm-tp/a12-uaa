// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.security.login.internal;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.internal.RedirectSupport;
import com.mgmtp.a12.uaa.authentication.internal.StandardJsonHandler;

public class UAAAuthenticationFilter extends AbstractAuthenticationProcessingFilter {

	private static final String URL_LOGIN_TEMPLATE = "/user/%s/login";
	private AuthenticationType type;
	private StandardJsonHandler standardJsonHandler;
	private RedirectSupport loginRedirectSupport;

	public UAAAuthenticationFilter(String context, RedirectSupport loginRedirectSupport, AuthenticationManager authenticationManager,
		StandardJsonHandler standardJsonHandler, AuthenticationType type) {
		super(PathPatternRequestMatcher.withDefaults()
				.matcher(org.springframework.http.HttpMethod.POST, context + URL_LOGIN_TEMPLATE.formatted(StringUtils.lowerCase(type.name()))),
			authenticationManager);
		this.type = type;
		this.standardJsonHandler = standardJsonHandler;
		this.loginRedirectSupport = loginRedirectSupport;
	}

	@Override
	public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
		throws AuthenticationException, IOException, ServletException {

		String body = IOUtils.toString(request.getReader());
		LoginRequest loginRequest = standardJsonHandler.convertFromJson(body, LoginRequest.class);
		String username = "";
		String password = "";
		if (loginRequest != null) {
			username = loginRequest.getUsername();
			password = loginRequest.getPassword();
		}
		username = StringUtils.trimToEmpty(username);

		TypedUsernamePasswordAuthenticationToken<?> authRequest = new TypedUsernamePasswordAuthenticationToken<Void>(username, password, type);
		loginRedirectSupport.addCookies(request, response);

		return getAuthenticationManager().authenticate(authRequest);
	}
}
