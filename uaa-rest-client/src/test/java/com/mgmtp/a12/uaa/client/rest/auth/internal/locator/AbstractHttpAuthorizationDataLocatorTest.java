// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal.locator;

import java.net.HttpCookie;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.internal.RequestKeys;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;

public class AbstractHttpAuthorizationDataLocatorTest {

	private AbstractHttpAuthorizationDataLocator abstractHttpAuthorizationDataLocator = new AbstractHttpAuthorizationDataLocator();

	@Test
	void convertDataTestSuccessful() {
		List<HttpCookie> cookies = new ArrayList<>();
		cookies.add(new HttpCookie(RequestKeys.SESSION_KEY, "sessionData"));
		String authToken = "token data";
		String url = "http://localhost:8080";

		AuthorizationData authorizationData = abstractHttpAuthorizationDataLocator.convertData(cookies, authToken, "50", url, TokenType.UAABEARER);

		Assertions.assertEquals(authToken, authorizationData.getAuthenticationToken());
		Assertions.assertEquals(50, authorizationData.getTokenRenewInSeconds());
		Assertions.assertEquals(TokenType.UAABEARER, authorizationData.getAuthenticationTokenType());
		Assertions.assertEquals("sessionData", authorizationData.getSessionId());
	}

	@Test
	void convertDataTestFail() {
		List<HttpCookie> cookies = new ArrayList<>();
		cookies.add(new HttpCookie(RequestKeys.SESSION_KEY, "sessionData"));
		String authToken = " ";
		String authTokenExpiration = String.valueOf(Instant.now().toEpochMilli());
		String url = "http://localhost:8080";

		RuntimeException runtimeException = Assertions.assertThrows(RuntimeException.class, () ->
			abstractHttpAuthorizationDataLocator.convertData(cookies, authToken, authTokenExpiration, url, TokenType.UAABEARER));

		Assertions.assertEquals("Unable convert credentials. Is your credentials valid ? - missing auth token in page %s".formatted(url),
			runtimeException.getMessage());
	}

}