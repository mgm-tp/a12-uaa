// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties.Cookie.SameSite;
import com.mgmtp.a12.uaa.authentication.internal.RedirectSupport;
import com.mgmtp.a12.uaa.authentication.jwt.internal.CookieUtil;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SameSiteFilterTest {

	private static final String REDIRECT_URL = "http://localhost:8080/";

	@ParameterizedTest
	@EnumSource(value = SameSite.class, names = "UNSET", mode = EnumSource.Mode.EXCLUDE)
	public void addsSameSiteToCookieAddedBeforeResponseIsCommitted(SameSite sameSite) throws Exception {
		MockHttpServletRequest request = new MockHttpServletRequest();
		MockHttpServletResponse response = new MockHttpServletResponse();

		new SameSiteFilter(sameSite).doFilter(request, response, (req, resp) -> {
			HttpServletResponse httpResponse = (HttpServletResponse) resp;
			httpResponse.addCookie(CookieUtil.createCookie(RedirectSupport.COOKIE_SUCCESS, REDIRECT_URL, null, request, true, true, 600));
			// the SAML authentication request filter commits the response by redirecting to the IdP
			httpResponse.sendRedirect("https://idp.example.com/sso");
		});

		assertTrue(response.isCommitted());
		assertEquals(SameSiteFilter.toAttributeValue(sameSite), response.getCookie(RedirectSupport.COOKIE_SUCCESS).getAttribute("SameSite"));
	}

	@Test
	public void doesNotAddSameSiteWhenUnset() throws Exception {
		MockHttpServletResponse response = filter(SameSite.UNSET, (req, resp) -> {
			((HttpServletResponse) resp).addCookie(new Cookie(RedirectSupport.COOKIE_SUCCESS, REDIRECT_URL));
			((HttpServletResponse) resp).addHeader(HttpHeaders.SET_COOKIE, "TEST=value; Path=/");
		});

		assertNull(response.getCookie(RedirectSupport.COOKIE_SUCCESS).getAttribute("SameSite"));
		assertFalse(response.getHeaders(HttpHeaders.SET_COOKIE).stream().anyMatch(header -> header.contains("SameSite")));
	}

	@Test
	public void keepsExistingSameSiteOfCookie() throws Exception {
		MockHttpServletResponse response = filter(SameSite.NONE, (req, resp) -> {
			Cookie cookie = new Cookie(RedirectSupport.COOKIE_SUCCESS, REDIRECT_URL);
			cookie.setAttribute("SameSite", "Lax");
			((HttpServletResponse) resp).addCookie(cookie);
		});

		assertEquals("Lax", response.getCookie(RedirectSupport.COOKIE_SUCCESS).getAttribute("SameSite"));
	}

	@Test
	public void skipsSessionCookie() throws Exception {
		MockHttpServletResponse response = filter(SameSite.NONE, (req, resp) -> {
			((HttpServletResponse) resp).addCookie(new Cookie("JSESSIONID", "123"));
			((HttpServletResponse) resp).addHeader(HttpHeaders.SET_COOKIE, "JSESSIONID=456; Path=/");
		});

		assertNull(response.getCookie("JSESSIONID").getAttribute("SameSite"));
		assertFalse(response.getHeaders(HttpHeaders.SET_COOKIE).stream().anyMatch(header -> header.contains("SameSite")));
	}

	@Test
	public void addsSameSiteToSetCookieHeaderOnce() throws Exception {
		MockHttpServletResponse response = filter(SameSite.NONE, (req, resp) -> {
			((HttpServletResponse) resp).addHeader(HttpHeaders.SET_COOKIE, "TEST=value; Path=/; Secure");
			((HttpServletResponse) resp).addHeader(HttpHeaders.SET_COOKIE, "TEST2=value; Path=/; samesite=Strict");
			((HttpServletResponse) resp).addHeader(HttpHeaders.LOCATION, "/somewhere");
		});

		// MockHttpServletResponse re-renders Set-Cookie headers, hence the normalized "SameSite" spelling of TEST2
		assertEquals(List.of("TEST=value; Path=/; Secure; SameSite=None", "TEST2=value; Path=/; SameSite=Strict"),
			response.getHeaders(HttpHeaders.SET_COOKIE));
		assertEquals("/somewhere", response.getHeader(HttpHeaders.LOCATION));
	}

	@Test
	public void doesNotModifyCookieInstanceOfCaller() throws Exception {
		Cookie cookie = new Cookie(RedirectSupport.COOKIE_FAILURE, REDIRECT_URL);
		filter(SameSite.STRICT, (req, resp) -> ((HttpServletResponse) resp).addCookie(cookie));

		assertNull(cookie.getAttribute("SameSite"));
	}

	private MockHttpServletResponse filter(SameSite sameSite, FilterChain chain) throws Exception {
		MockHttpServletResponse response = new MockHttpServletResponse();
		new SameSiteFilter(sameSite).doFilter(new MockHttpServletRequest(), response, chain);
		return response;
	}
}
