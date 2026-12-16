// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal;

import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Stream;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.apache.commons.lang3.StringUtils;

public class CookieUtil {

	/**
	 * Secured attribute is detected by the request scheme.
	 */
	public static Cookie createCookie(String name, String value, String domain, HttpServletRequest request, boolean httpOnly, Integer maxAgeSeconds) {
		return createCookie(name, value, domain, request, httpOnly, false, maxAgeSeconds);
	}

	public static Cookie createCookie(String name, String value, String domain, HttpServletRequest request, boolean httpOnly, boolean secure,
		Integer maxAgeSeconds) {
		Cookie c = new Cookie(name, value);
		String contextPath = request.getServletContext().getContextPath();
		c.setPath(StringUtils.isEmpty(contextPath) ? "/" : contextPath);
		if (StringUtils.isNotBlank(domain)) {
			c.setDomain(domain);
		}
		c.setHttpOnly(httpOnly);
		c.setSecure(secure);
		c.setMaxAge(maxAgeSeconds);
		return c;
	}

	public static Optional<String> locateCookie(HttpServletRequest request, String cookieName) {
		return locateCookie(request.getCookies(), cookieName);
	}

	public static Optional<String> locateCookie(Cookie[] cookies, String cookieName) {

		Optional<String> cookieValue = Optional.ofNullable(cookies).map(Arrays::stream).orElse(Stream.empty())
			.filter(cookie -> cookie.getName().equals(cookieName))
			.findFirst()
			.map(cookie -> cookie.getValue());

		return cookieValue;
	}

	public static void removeCookie(String name, HttpServletRequest request, HttpServletResponse response) {
		Cookie c = CookieUtil.createCookie(name, "", null, request, false, true, 0);
		response.addCookie(c);
	}
}
