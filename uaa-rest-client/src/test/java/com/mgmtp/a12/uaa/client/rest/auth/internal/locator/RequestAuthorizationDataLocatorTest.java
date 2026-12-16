// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal.locator;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;

public class RequestAuthorizationDataLocatorTest {

	private RequestAuthorizationDataLocator requestAuthorizationDataLocator = new RequestAuthorizationDataLocator(HttpHeaders.AUTHORIZATION);
	private MockHttpServletRequest request = new MockHttpServletRequest();
	private String baseUrl = "http://localhost:8080";
	private String authToken = "token data";

	@Test
	void convertTest() {
		request.addHeader(HttpHeaders.COOKIE, "JSESSIONID=\"sessionData\"");
		request.addHeader(HttpHeaders.AUTHORIZATION, authToken);
		request.setRequestURI(baseUrl);

		AuthorizationData authorizationData = requestAuthorizationDataLocator.convert(request);

		Assertions.assertEquals(authToken, authorizationData.getAuthenticationToken());
		Assertions.assertEquals(TokenType.DELEGATED, authorizationData.getAuthenticationTokenType());
		Assertions.assertEquals("sessionData", authorizationData.getSessionId());
	}

}