// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.integration;

import java.io.IOException;

import jakarta.servlet.http.Cookie;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.RedirectStrategy;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties.Redirect;
import com.mgmtp.a12.uaa.authentication.internal.RedirectSupport;

public class RedirectSupportTest {

	private RedirectSupport samlRedirectSupport;
	private RedirectStrategy redirectStrategy = new DefaultRedirectStrategy();

	@BeforeEach
	void setUp() {
		Redirect redirect = new Redirect();
		redirect.getSuccess().setUrl("http://localhost:8080/");
		redirect.setUrlPattern("http://localhost:8080/");
		samlRedirectSupport = new RedirectSupport(redirect, false, false, 180);
	}

	@Test
	public void removeFailureCookieRedirect() throws IOException {
		MockHttpServletRequest request = new MockHttpServletRequest();
		MockHttpServletResponse response = new MockHttpServletResponse();
		request.setCookies(new Cookie(RedirectSupport.COOKIE_FAILURE, "http://localhost:8080/"));
		samlRedirectSupport.performFailureRedirect(redirectStrategy, request, response, null);
		Assertions.assertEquals("", response.getCookies()[0].getValue());
		Assertions.assertEquals(0, response.getCookies()[0].getMaxAge());
	}

	@Test
	@Disabled
	public void removeSuccessCookieRedirect() throws IOException {
		MockHttpServletRequest request = new MockHttpServletRequest();
		MockHttpServletResponse response = new MockHttpServletResponse();
		request.setCookies(new Cookie(RedirectSupport.COOKIE_SUCCESS, "http://localhost:8080/"));
		samlRedirectSupport.performSuccessRedirect(redirectStrategy, request, response, null);
		Assertions.assertEquals("", response.getCookies()[0].getValue());
		Assertions.assertEquals(0, response.getCookies()[0].getMaxAge());
	}

	@Test
	public void redirectUrlWithEmptyValueSupport() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		MockHttpServletResponse response = new MockHttpServletResponse();
		request.addParameter("uaa_success", "");
		Assertions.assertDoesNotThrow(() -> {
			samlRedirectSupport.addCookies(request, response);
		});
	}

	@Test
	public void redirectUrlWithNotEmptyValueAndValidateWrongSupport() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		MockHttpServletResponse response = new MockHttpServletResponse();
		request.addParameter("uaa_success", "http://localhost:8080/abc");
		Assertions.assertThrows(RuntimeException.class, () -> {
			samlRedirectSupport.addCookies(request, response);
		});
	}

	@Test
	public void redirectUrlWithNotEmptyValueAndValidateRightSupport() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		MockHttpServletResponse response = new MockHttpServletResponse();
		request.addHeader("uaa_success", "http://localhost:8080/");
		Assertions.assertDoesNotThrow(() -> {
			samlRedirectSupport.addCookies(request, response);
		});
	}

}
