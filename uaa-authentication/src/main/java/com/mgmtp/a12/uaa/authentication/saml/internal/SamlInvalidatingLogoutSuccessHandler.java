// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;

import com.mgmtp.a12.uaa.authentication.saml.UaaSaml2LogoutRequestRepository;

public class SamlInvalidatingLogoutSuccessHandler implements LogoutSuccessHandler {

	private LogoutSuccessHandler delegate;
	private UaaSaml2LogoutRequestRepository samlRepository;

	public SamlInvalidatingLogoutSuccessHandler(LogoutSuccessHandler delegate, UaaSaml2LogoutRequestRepository samlRepository) {
		this.delegate = delegate;
		this.samlRepository = samlRepository;
	}

	@Override
	public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
		//deletes the cache entry (if configured) and underlying data from repository. 
		samlRepository.removeLogoutRequestAndGetToken(request, response);
		delegate.onLogoutSuccess(request, response, authentication);
	}

}
