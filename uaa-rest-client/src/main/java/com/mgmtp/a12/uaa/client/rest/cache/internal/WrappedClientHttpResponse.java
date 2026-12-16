// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.cache.internal;

import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.ClientHttpResponse;

import com.mgmtp.a12.uaa.client.rest.cache.internal.CacheInterceptor.CacheCallback;

public class WrappedClientHttpResponse implements ClientHttpResponse {

	private static final Logger LOGGER = LoggerFactory.getLogger(WrappedClientHttpResponse.class);

	private ClientHttpResponse response;
	private WrappedInputStream wrappedInputStream;
	private CacheInterceptor.CacheCallback cacheCallback;

	public WrappedClientHttpResponse(ClientHttpResponse response, CacheCallback cacheCallback) {
		this.response = response;
		this.cacheCallback = cacheCallback;
	}

	@Override
	public InputStream getBody() throws IOException {
		wrappedInputStream = new WrappedInputStream(response.getBody());
		return wrappedInputStream;
	}

	@Override
	public HttpHeaders getHeaders() {
		return response.getHeaders();
	}

	@Override
	public HttpStatus getStatusCode() throws IOException {
		return HttpStatus.resolve(response.getStatusCode().value());
	}


	@Override
	public String getStatusText() throws IOException {
		return response.getStatusText();
	}

	@Override
	public void close() {
		Optional.ofNullable(wrappedInputStream).ifPresent((stream) -> {
			try {
				stream.close();
				byte[] cachedContent = wrappedInputStream.getBody();
				CachedClientData cachedClientData = CachedClientData.builder()
					.withCachedContent(cachedContent)
					.withHeaders(getHeaders())
					.withStatusCode(getStatusCode())
					.withStatusText(getStatusText()).build();

				cacheCallback.insertIntoCache(cachedClientData);
			} catch (IOException e) {
				LOGGER.error("Unable to close the input stream", e);
			}
		});
		wrappedInputStream = null;
	}
}
