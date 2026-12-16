// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.converter.HttpMessageConverter;

import com.mgmtp.a12.connector.rest.ResponseErrorHandler;
import com.mgmtp.a12.uaa.client.rest.config.common.UrlProperty;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientAuthenticationProperties;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;

public class UAARestClientFactoryBuilderTest {

	private UAARestClientProperties uaaRestClientProperties;
	private ClientHttpRequestInterceptor[] interceptors;
	private ResponseErrorHandler[] errorHandlers;
	private List<HttpMessageConverter<?>> messageConverters;

	@BeforeEach
	void setUp() {
		uaaRestClientProperties = new UAARestClientProperties();
		uaaRestClientProperties.setSelfconfiguration(new UrlProperty("http://localhost:8080/uaa-authentication/selfconfigure"));
		uaaRestClientProperties.setUaaBase(new UrlProperty("http://localhost:8080"));
		uaaRestClientProperties.setAuthorizationHeaderName("Authorization");
		uaaRestClientProperties.setGeneratedTokenHeaderName("access_token");
		uaaRestClientProperties.setGeneratedTokenRenewInSecondsHeaderName("token_renew_in_seconds");
		UAARestClientAuthenticationProperties authConfiguration = new UAARestClientAuthenticationProperties();
		authConfiguration.setUsername("admin");
		authConfiguration.setPassword("admin");
		uaaRestClientProperties.setAuthenticationType(AuthenticationType.DELEGATED);
		uaaRestClientProperties.setAuthenticationConfiguration(authConfiguration);

		interceptors = new ClientHttpRequestInterceptor[0];
		errorHandlers = new ResponseErrorHandler[0];
		messageConverters = new ArrayList<>();
	}

	@Test
	void buildTest() throws GeneralSecurityException, IOException {
		try (MockedStatic<UAARestClientPropertiesResolver> mockedStatic = Mockito.mockStatic(UAARestClientPropertiesResolver.class)) {
			mockedStatic.when(() -> UAARestClientPropertiesResolver.resolve(Mockito.any())).thenReturn(uaaRestClientProperties);

			UAARestClientFactory uaaRestClientFactory = UAARestClientFactoryBuilder
				.withConfiguration(uaaRestClientProperties)
				.withInterceptors(interceptors)
				.withErrorHandlers(errorHandlers)
				.withMessageConverters(messageConverters)
				.build();

			Assertions.assertNotNull(uaaRestClientFactory.getRestServerConnectorFactory());
			Assertions.assertNotNull(uaaRestClientFactory.getAuthenticationRestClient());
			Assertions.assertNotNull(uaaRestClientFactory.getAuthorizationRestClient());
			Assertions.assertNotNull(uaaRestClientFactory.getGetConnector());
			Assertions.assertNotNull(uaaRestClientFactory.getPostConnector());
			Assertions.assertNotNull(uaaRestClientFactory.getPutConnector());
			Assertions.assertNotNull(uaaRestClientFactory.getDeleteConnector());
			Assertions.assertNotNull(uaaRestClientFactory.getHeadConnector());
			Assertions.assertNotNull(uaaRestClientFactory.getOptionsConnector());
		}
	}

}