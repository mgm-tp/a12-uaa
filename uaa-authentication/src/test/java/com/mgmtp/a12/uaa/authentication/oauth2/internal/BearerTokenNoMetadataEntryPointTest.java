// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.oauth2.internal;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.server.resource.BearerTokenError;

class BearerTokenNoMetadataEntryPointTest {

	private final BearerTokenNoMetadataEntryPoint entryPoint = new BearerTokenNoMetadataEntryPoint();

	@Test
	void invalidTokenReturns401WithoutResourceMetadata() {
		MockHttpServletResponse response = commence(new OAuth2AuthenticationException(new BearerTokenError(
			"invalid_token", HttpStatus.UNAUTHORIZED, "The token expired", "https://example.com/err")));

		Assertions.assertEquals(HttpStatus.UNAUTHORIZED.value(), response.getStatus());
		String header = response.getHeader(HttpHeaders.WWW_AUTHENTICATE);
		Assertions.assertTrue(header.startsWith("Bearer "));
		Assertions.assertTrue(header.contains("error=\"invalid_token\""));
		Assertions.assertTrue(header.contains("error_description=\"The token expired\""));
		Assertions.assertTrue(header.contains("error_uri=\"https://example.com/err\""));
		// the whole point of this entry point: never advertise the discovery pointer
		Assertions.assertFalse(header.contains("resource_metadata"));
	}

	@Test
	void insufficientScopeKeepsErrorStatusAndScope() {
		MockHttpServletResponse response = commence(new OAuth2AuthenticationException(new BearerTokenError(
			"insufficient_scope", HttpStatus.FORBIDDEN, "Needs more scope", null, "profile")));

		Assertions.assertEquals(HttpStatus.FORBIDDEN.value(), response.getStatus());
		String header = response.getHeader(HttpHeaders.WWW_AUTHENTICATE);
		Assertions.assertTrue(header.contains("error=\"insufficient_scope\""));
		Assertions.assertTrue(header.contains("scope=\"profile\""));
		Assertions.assertFalse(header.contains("resource_metadata"));
	}

	@Test
	void nonOauthExceptionReturnsPlainBearerChallenge() {
		MockHttpServletResponse response = commence(new BadCredentialsException("nope"));

		Assertions.assertEquals(HttpStatus.UNAUTHORIZED.value(), response.getStatus());
		Assertions.assertEquals("Bearer", response.getHeader(HttpHeaders.WWW_AUTHENTICATE));
	}

	private MockHttpServletResponse commence(org.springframework.security.core.AuthenticationException exception) {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/companies");
		MockHttpServletResponse response = new MockHttpServletResponse();
		entryPoint.commence(request, response, exception);
		return response;
	}

}
