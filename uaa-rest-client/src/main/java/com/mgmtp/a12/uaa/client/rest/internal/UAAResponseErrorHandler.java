// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.internal;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;

import com.mgmtp.a12.connector.rest.ResponseErrorHandler;
import com.mgmtp.a12.uaa.client.rest.UAARestClientException;

public class UAAResponseErrorHandler implements ResponseErrorHandler {
	
	
	private static final Logger LOGGER = LoggerFactory.getLogger(UAAResponseErrorHandler.class);


	@Override
	public void handleError(HttpRequest request, ClientHttpResponse response) throws IOException {
		HttpStatus statusCode = HttpStatus.resolve(response.getStatusCode().value());
		if (statusCode == HttpStatus.FORBIDDEN || statusCode == HttpStatus.UNAUTHORIZED) {
			LOGGER.error("Request failed with code: [{}]", response.getStatusCode().value());
			throw new UAARestClientException(statusCode, response.getStatusText());
		}
	}

}
