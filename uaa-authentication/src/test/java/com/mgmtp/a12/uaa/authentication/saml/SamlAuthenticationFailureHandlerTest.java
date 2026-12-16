// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml;

import java.io.IOException;

import jakarta.servlet.ServletException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationServiceException;

import com.mgmtp.a12.uaa.authentication.internal.RedirectSupport;
import com.mgmtp.a12.uaa.authentication.saml.internal.SamlAuthenticationFailureHandler;

@ExtendWith(MockitoExtension.class)
public class SamlAuthenticationFailureHandlerTest {

	@Mock
	RedirectSupport samlLoginRedirectSupport;

	@InjectMocks
	private SamlAuthenticationFailureHandler samlAuthenticationFailureHandler;

	@Test
	public void testSendRedirectSupport() throws ServletException, IOException {
		MockHttpServletRequest httpRequest = new MockHttpServletRequest();
		MockHttpServletResponse httpResponse = new MockHttpServletResponse();
		samlAuthenticationFailureHandler.onAuthenticationFailure(httpRequest, httpResponse, new AuthenticationServiceException("AuthenticationException"));
		Mockito.verify(samlLoginRedirectSupport, Mockito.atLeastOnce()).performFailureRedirect(Mockito.any(), Mockito.any(), Mockito.any(), Mockito.any());
	}

}
