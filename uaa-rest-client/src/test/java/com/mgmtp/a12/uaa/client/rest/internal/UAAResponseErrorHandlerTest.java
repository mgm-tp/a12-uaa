// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.internal;

import java.io.IOException;
import java.net.URI;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.mock.http.client.MockClientHttpResponse;

import com.mgmtp.a12.uaa.client.rest.UAARestClientException;

public class UAAResponseErrorHandlerTest {

	private UAAResponseErrorHandler uaaResponseErrorHandler = new UAAResponseErrorHandler();

	@Test
	void handleErrorTestForbidden() throws IOException {
		MockClientHttpRequest request = new MockClientHttpRequest(HttpMethod.GET, URI.create("http://localhost:8080/test"));
		ClientHttpResponse response = new MockClientHttpResponse(new byte[] {}, HttpStatus.FORBIDDEN);

		UAARestClientException uaaRestClientException = Assertions.assertThrows(UAARestClientException.class, () ->
			uaaResponseErrorHandler.handleError(request, response));

		Assertions.assertEquals(HttpStatus.FORBIDDEN, uaaRestClientException.getStatus());
	}

	@Test
	void handleErrorTestUnauthorized() throws IOException {
		MockClientHttpRequest request = new MockClientHttpRequest(HttpMethod.GET, URI.create("http://localhost:8080/test"));
		ClientHttpResponse response = new MockClientHttpResponse(new byte[] {}, HttpStatus.UNAUTHORIZED);

		UAARestClientException uaaRestClientException = Assertions.assertThrows(UAARestClientException.class, () ->
			uaaResponseErrorHandler.handleError(request, response));

		Assertions.assertEquals(HttpStatus.UNAUTHORIZED, uaaRestClientException.getStatus());
		Assertions.assertEquals(HttpStatus.UNAUTHORIZED.getReasonPhrase(), uaaRestClientException.getMessage());
	}

	@Test
	void handleErrorTestOk() throws IOException {
		MockClientHttpRequest request = new MockClientHttpRequest(HttpMethod.GET, URI.create("http://localhost:8080/test"));
		ClientHttpResponse response = new MockClientHttpResponse(new byte[] {}, HttpStatus.OK);

		// Should not throw for OK status
		Assertions.assertDoesNotThrow(() -> uaaResponseErrorHandler.handleError(request, response));
	}

}