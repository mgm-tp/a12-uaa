// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties.Cookie.SameSite;

/**
 * Adds the configured {@code SameSite} attribute to the cookies written within the SAML security filter chain
 * (e.g. {@code uaa_success} / {@code uaa_failure}), except the session cookie and cookies which already define one.
 * <p>
 * The response is wrapped so the attribute is applied when the cookie is added. Rewriting the {@code Set-Cookie}
 * headers after the filter chain has no effect once the response is committed (e.g. by a redirect to the IdP).
 */
public class SameSiteFilter implements Filter {

	private static final String SAME_SITE_NAME = "SameSite";
	private static final String COOKIE_SESSION = "JSESSIONID";

	private final SameSite sameSiteValue;

	public SameSiteFilter(SameSite sameSiteValue) {
		this.sameSiteValue = sameSiteValue;
	}

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
		if (sameSiteValue == null || SameSite.UNSET == sameSiteValue) {
			chain.doFilter(request, response);
			return;
		}
		chain.doFilter(request, new SameSiteResponseWrapper((HttpServletResponse) response, toAttributeValue(sameSiteValue)));
	}

	static String toAttributeValue(SameSite sameSite) {
		return StringUtils.capitalize(sameSite.name().toLowerCase(Locale.ROOT));
	}

	private static final class SameSiteResponseWrapper extends HttpServletResponseWrapper {

		private final String sameSite;

		private SameSiteResponseWrapper(HttpServletResponse response, String sameSite) {
			super(response);
			this.sameSite = sameSite;
		}

		@Override
		public void addCookie(Cookie cookie) {
			if (cookie == null || COOKIE_SESSION.equalsIgnoreCase(cookie.getName()) || cookie.getAttribute(SAME_SITE_NAME) != null) {
				super.addCookie(cookie);
				return;
			}
			Cookie sameSiteCookie = (Cookie) cookie.clone();
			sameSiteCookie.setAttribute(SAME_SITE_NAME, sameSite);
			super.addCookie(sameSiteCookie);
		}

		@Override
		public void addHeader(String name, String value) {
			super.addHeader(name, applySameSite(name, value));
		}

		@Override
		public void setHeader(String name, String value) {
			super.setHeader(name, applySameSite(name, value));
		}

		private String applySameSite(String headerName, String headerValue) {
			if (!HttpHeaders.SET_COOKIE.equalsIgnoreCase(headerName)
				|| StringUtils.isBlank(headerValue)
				|| StringUtils.startsWithIgnoreCase(headerValue.trim(), COOKIE_SESSION + "=")
				|| hasSameSiteAttribute(headerValue)) {
				return headerValue;
			}
			return "%s; %s=%s".formatted(headerValue, SAME_SITE_NAME, sameSite);
		}

		private static boolean hasSameSiteAttribute(String headerValue) {
			return Arrays.stream(headerValue.split(";"))
				.map(String::trim)
				.anyMatch(part -> StringUtils.startsWithIgnoreCase(part, SAME_SITE_NAME + "="));
		}
	}
}
