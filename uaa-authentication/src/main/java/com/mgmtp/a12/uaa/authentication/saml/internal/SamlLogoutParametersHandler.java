// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutHandler;

import com.mgmtp.a12.uaa.authentication.internal.RedirectSupport;
import com.mgmtp.a12.uaa.authentication.internal.RedirectType;
import com.mgmtp.a12.uaa.authentication.internal.RedirectType.Type;

public class SamlLogoutParametersHandler implements LogoutHandler {

	@Inject
	@RedirectType(type = Type.LOGOUT)
	private RedirectSupport logoutRedirectSupport;

	@Override
	public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
		logoutRedirectSupport.addCookies(request, response);
	}

}
