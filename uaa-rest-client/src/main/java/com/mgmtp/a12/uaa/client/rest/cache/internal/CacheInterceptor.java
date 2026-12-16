// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.cache.internal;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

public class CacheInterceptor implements ClientHttpRequestInterceptor {

	private static final Logger LOGGER = LoggerFactory.getLogger(CacheInterceptor.class);

	private CacheService cacheService;

	public CacheInterceptor(CacheService cacheService) {
		this.cacheService = cacheService;
	}

	@Override
	public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
		HttpMethod method = request.getMethod();
		if (method == HttpMethod.GET) {
			CacheCallback callback = new CacheCallback(cacheService, request);
			return cacheService.get(request)
				.map(data -> new CacheClientHttpResponse(data))
				.map(ClientHttpResponse.class::cast)
				.orElseGet(() -> {
					try {
						return new WrappedClientHttpResponse(execution.execute(request, body), callback);
					} catch (IOException e) {
						LOGGER.error("Wrong to execute request", e);
					}
					return null;
				});
		}
		return execution.execute(request, body);
	}

	static class CacheCallback {
		private CacheService cacheService;
		private HttpRequest request;

		public CacheCallback(CacheService cacheService, HttpRequest request) {
			this.request = request;
			this.cacheService = cacheService;
		}

		void insertIntoCache(CachedClientData cacheValue) {
			cacheService.put(request, cacheValue);
		}
	}
}