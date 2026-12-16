// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal;

import java.net.HttpCookie;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;

public class CookieSupport {

	private static final Logger LOGGER = LoggerFactory.getLogger(CookieSupport.class);

	public static List<String> createCookies(AuthorizationData credentialStore) {
		List<String> cookies = new LinkedList<>();
		cookies.add(new HttpCookie(RequestKeys.SESSION_KEY, credentialStore.getSessionId()).toString());
		return cookies;
	}

	public static List<HttpCookie> convert(List<String> cookies) {
		if (!CollectionUtils.isEmpty(cookies)) {
			try {
				return HttpCookie.parse("set-cookie2:" + StringUtils.join(cookies, ","));
			} catch (IllegalArgumentException | NullPointerException e) {
				LOGGER.error("Unable to convert to HttpCookie from String", e);
			}
		}
		return Collections.emptyList();
	}

	public static Optional<HttpCookie> findCookie(Collection<HttpCookie> cookies, String cookieName) {

		return cookies.stream()
			.filter(cookie -> cookieName.equals(cookie.getName()))
			.findFirst();
	}
}
