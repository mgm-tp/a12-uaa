// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.autoconfigure;

import java.util.Optional;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.inject.Inject;

import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.http.client.ClientHttpRequestInterceptor;

import com.mgmtp.a12.uaa.client.rest.UAARestClientAuthorizationConfig;
import com.mgmtp.a12.uaa.client.rest.UAARestClientInterceptorFactory;
import com.mgmtp.a12.uaa.client.rest.cache.CacheNameMapper;
import com.mgmtp.a12.uaa.client.rest.cache.internal.CacheService;
import com.mgmtp.a12.uaa.client.rest.cache.internal.PathCacheNameMapper;
import com.mgmtp.a12.uaa.client.rest.internal.UAAResponseErrorHandler;

public class UAAInterceptorsConfiguration {

	@Inject
	private UAARestClientAutoconfigProperties uaaRestClientAutoconfigProperties;
	@Inject
	private Optional<CacheManager> cacheManager;

	private UAARestClientAuthorizationConfig authorizationSetup;

	@PostConstruct
	void setUp() throws Exception {
		createInterceptors();
	}

	@PreDestroy
	void tearDown() {
		if (authorizationSetup != null) {
			authorizationSetup.close();
		}
	}

	private void createInterceptors() {
		CacheManager restClientCacheManager = null;
		if (uaaRestClientAutoconfigProperties.getRest().getCache().isEnabled()) {
			restClientCacheManager = CacheManagerSupport.requireCacheManager(cacheManager);
		}
		CacheNameMapper[] cacheMappers = createCacheMappers();
		authorizationSetup =
			UAARestClientInterceptorFactory.createAuthorizationInterceptorWithCaching(uaaRestClientAutoconfigProperties.getRest(), restClientCacheManager,
				cacheMappers);
	}

	private CacheNameMapper[] createCacheMappers() {
		return uaaRestClientAutoconfigProperties.getRest().getCache().getMapping().stream()
			.map(mappingConfig -> new PathCacheNameMapper(mappingConfig.getCachePathPattern(), mappingConfig.getRegionPattern(), mappingConfig.getStaticName()))
			.toArray(size -> new PathCacheNameMapper[size]);
	}

	@Bean
	public ClientHttpRequestInterceptor authorizationInterceptor() {
		return authorizationSetup.getAuthorizationInterceptor();
	}

	@Bean
	public ClientHttpRequestInterceptor restCacheInterceptor() {
		return authorizationSetup.getCacheInterceptor();
	}

	@Bean
	public ClientHttpRequestInterceptor acceptInterceptor() {
		return UAARestClientInterceptorFactory.createAcceptHeaderInterceptor();
	}

	@Bean
	public UAAResponseErrorHandler uaaResponseErrorHandler() {
		return new UAAResponseErrorHandler();
	}

	@Bean
	public CacheService cacheService() {
		return authorizationSetup.getCacheService();
	}
}
