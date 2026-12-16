// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.springframework.cache.CacheManager;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.converter.HttpMessageConverter;

import com.mgmtp.a12.connector.rest.ResponseErrorHandler;
import com.mgmtp.a12.uaa.client.rest.cache.CacheNameMapper;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;

public class UAARestClientFactoryBuilder {

	private UAARestClientProperties uaaRestClientProperties;
	private ClientHttpRequestInterceptor[] interceptors;
	private ResponseErrorHandler[] errorHandlers;
	private List<HttpMessageConverter<?>> messageConverters;
	private CacheNameMapper[] cacheNameMappers = new CacheNameMapper[0];
	private CacheManager cacheManager;
	private CloseableHttpClient httpClient;

	private UAARestClientFactoryBuilder(UAARestClientProperties uaaRestClientProperties) {
		this.uaaRestClientProperties = uaaRestClientProperties;
	}

	public static UAARestClientFactoryBuilder withConfiguration(UAARestClientProperties clientConfiguration) {
		return new UAARestClientFactoryBuilder(clientConfiguration);
	}

	public UAARestClientFactoryBuilder withInterceptors(ClientHttpRequestInterceptor... interceptors) {
		this.interceptors = interceptors;
		return this;
	}

	public UAARestClientFactoryBuilder withMessageConverters(List<HttpMessageConverter<?>> messageConverters) {
		this.messageConverters = messageConverters;
		return this;
	}

	public UAARestClientFactoryBuilder withErrorHandlers(ResponseErrorHandler... errorHandlers) {
		this.errorHandlers = errorHandlers;
		return this;
	}

	public UAARestClientFactoryBuilder withCache(CacheNameMapper... cacheNameMappers) {
		this.cacheNameMappers = cacheNameMappers;
		return this;
	}

	public UAARestClientFactoryBuilder withCacheManager(CacheManager cacheManager) {
		this.cacheManager = cacheManager;
		return this;
	}

	public UAARestClientFactoryBuilder withHttpClient(CloseableHttpClient httpClient) {
		this.httpClient = httpClient;
		return this;
	}

	public UAARestClientFactory build()
		throws GeneralSecurityException, IOException {
		UAARestClientProperties finalConfiguration = UAARestClientPropertiesResolver.resolve(uaaRestClientProperties);
		return new UAARestClientFactory(finalConfiguration, httpClient, interceptors, errorHandlers, messageConverters, cacheManager, cacheNameMappers);
	}

	public UAARestClientFactory buildWithInjectedBeans()
		throws GeneralSecurityException, IOException {
		UAARestClientProperties finalConfiguration = UAARestClientPropertiesResolver.resolve(uaaRestClientProperties);
		return new UAARestClientFactory(finalConfiguration, httpClient, interceptors, messageConverters, errorHandlers);
	}

}
