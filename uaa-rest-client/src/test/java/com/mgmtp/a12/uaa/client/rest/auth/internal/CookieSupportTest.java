// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal;

import java.net.HttpCookie;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;

public class CookieSupportTest {

	@Test
	void createCookiesTest() {
		List<String> cookies = CookieSupport.createCookies(new AuthorizationData("tokenData", TokenType.BEARER, "sessionData", 300));

		Assertions.assertEquals(1, cookies.size());
		Assertions.assertEquals("JSESSIONID=\"sessionData\"", cookies.get(0));
	}

	@Test
	void convertTestSuccessful() {
		List<String> cookies = new ArrayList<>();
		cookies.add("JSESSIONID=\"sessionData\"");

		List<HttpCookie> convert = CookieSupport.convert(cookies);

		Assertions.assertFalse(convert.isEmpty());
		Assertions.assertEquals("JSESSIONID", convert.get(0).getName());
		Assertions.assertEquals("sessionData", convert.get(0).getValue());
	}

	@Test
	void convertTestFail() {
		List<String> cookies = new ArrayList<>();
		cookies.add(null);

		List<HttpCookie> convert = CookieSupport.convert(cookies);

		Assertions.assertTrue(convert.isEmpty());
	}

	@Test
	void findCookieTest() {
		List<HttpCookie> cookies = new ArrayList<>();
		cookies.add(new HttpCookie(RequestKeys.SESSION_KEY, "sessionData"));

		Optional<HttpCookie> cookie = CookieSupport.findCookie(cookies, RequestKeys.SESSION_KEY);

		Assertions.assertEquals("sessionData", cookie.get().getValue());
	}

}