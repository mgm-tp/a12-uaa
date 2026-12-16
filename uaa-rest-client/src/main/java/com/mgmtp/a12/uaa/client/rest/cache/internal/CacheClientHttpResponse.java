// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.cache.internal;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;

public class CacheClientHttpResponse implements ClientHttpResponse {

	private static final Logger LOGGER = LoggerFactory.getLogger(CacheClientHttpResponse.class);

	private CachedClientData cachedClientData;
	private InputStream dataStream;

	public CacheClientHttpResponse(CachedClientData cachedData) {
		this.cachedClientData = cachedData;
	}

	@Override
	public InputStream getBody() throws IOException {
		dataStream = new ByteArrayInputStream(cachedClientData.getCachedContent());
		return dataStream;
	}

	@Override
	public HttpHeaders getHeaders() {
		return cachedClientData.getHeaders();
	}

	@Override
	public HttpStatus getStatusCode() throws IOException {
		return cachedClientData.getStatusCode();
	}


	@Override
	public String getStatusText() throws IOException {
		return cachedClientData.getStatusText();
	}

	@Override
	public void close() {
		Optional.ofNullable(dataStream).ifPresent((stream) -> {
			try {
				stream.close();
			} catch (IOException e) {
				LOGGER.error("Unable to close the input stream", e);
			}
		});
	}
}
