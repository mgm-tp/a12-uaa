// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest;

import org.springframework.http.client.ClientHttpRequestInterceptor;

import com.mgmtp.a12.uaa.client.rest.auth.token.internal.RefreshTokenScheduler;
import com.mgmtp.a12.uaa.client.rest.cache.internal.CacheService;

public class UAARestClientAuthorizationConfig implements AutoCloseable {

	private ClientHttpRequestInterceptor authorizationInterceptor;
	private ClientHttpRequestInterceptor cacheInterceptor;
	private CacheService cacheService;
	private RefreshTokenScheduler refreshTokenScheduler;

	public UAARestClientAuthorizationConfig(ClientHttpRequestInterceptor authorizationInterceptor, ClientHttpRequestInterceptor cacheInterceptor,
		CacheService cacheService) {
		this(authorizationInterceptor, cacheInterceptor, cacheService, new RefreshTokenScheduler());
	}

	UAARestClientAuthorizationConfig(ClientHttpRequestInterceptor authorizationInterceptor, ClientHttpRequestInterceptor cacheInterceptor,
		CacheService cacheService, RefreshTokenScheduler refreshTokenScheduler) {
		this.authorizationInterceptor = authorizationInterceptor;
		this.cacheInterceptor = cacheInterceptor;
		this.cacheService = cacheService;
		this.refreshTokenScheduler = refreshTokenScheduler;
	}

	public ClientHttpRequestInterceptor getAuthorizationInterceptor() {
		return authorizationInterceptor;
	}

	public ClientHttpRequestInterceptor getCacheInterceptor() {
		return cacheInterceptor;
	}

	public CacheService getCacheService() {
		return cacheService;
	}

	/**
	 * Stops the token renewal of this configuration. Other UAA REST clients in the same JVM are not affected and keep
	 * renewing their tokens. The configuration cannot be reused afterwards.
	 */
	@Override
	public void close() {
		refreshTokenScheduler.close();
	}

}
