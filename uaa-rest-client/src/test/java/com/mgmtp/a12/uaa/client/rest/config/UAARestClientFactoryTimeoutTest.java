/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED “AS IS” AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
package com.mgmtp.a12.uaa.client.rest.config;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.Duration;
import java.util.ArrayList;

import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.util.Timeout;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.springframework.http.client.ClientHttpRequestInterceptor;

import com.mgmtp.a12.connector.rest.ResponseErrorHandler;
import com.mgmtp.a12.uaa.client.rest.config.common.UrlProperty;
import com.mgmtp.a12.uaa.client.rest.config.properties.CertificateProperties;
import com.mgmtp.a12.uaa.client.rest.config.properties.TimeoutProperties;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;

/**
 * Tests the HTTP timeout configuration of {@link UAARestClientFactory}.
 */
public class UAARestClientFactoryTimeoutTest {

	private static final String KEY_STORE_PATH = "classpath:/certificate/client.p12";
	private static final String KEY_STORE_PASSWORD = "clpassword";
	private static final String TRUST_STORE_PATH = "classpath:/certificate/truststore.p12";
	private static final String TRUST_STORE_PASSWORD = "kspassword";

	private UAARestClientProperties uaaRestClientProperties;

	@BeforeEach
	void setUp() {
		uaaRestClientProperties = new UAARestClientProperties();
		uaaRestClientProperties.setUaaBase(new UrlProperty("http://localhost:8080"));
		uaaRestClientProperties.setAuthenticationType(AuthenticationType.DELEGATED);
	}

	@Test
	void noTimeoutConfiguredKeepsDefaultClientOfConnector() throws GeneralSecurityException, IOException {
		Assertions.assertNull(createFactory().createHttpClientContext(uaaRestClientProperties, null),
			"Without any timeout configuration the REST server connector has to create its own default client");
	}

	@Test
	void singleTimeoutConfiguredCreatesOwnClient() throws GeneralSecurityException, IOException {
		uaaRestClientProperties.getTimeout().setResponseTimeout(Duration.ofSeconds(30));

		Assertions.assertNotNull(createFactory().createHttpClientContext(uaaRestClientProperties, null));
	}

	@Test
	void customHttpClientIsNotReplacedWithoutCertificates() throws GeneralSecurityException, IOException {
		uaaRestClientProperties.getTimeout().setResponseTimeout(Duration.ofSeconds(30));

		try (CloseableHttpClient customHttpClient = HttpClients.custom().build()) {
			Assertions.assertSame(customHttpClient, createFactory().createHttpClientContext(uaaRestClientProperties, customHttpClient));
		}
	}

	@Test
	void certificatesWithoutTimeoutConfigurationCreateSslClient() throws GeneralSecurityException, IOException {
		configureCertificates();

		Assertions.assertNotNull(createFactory().createHttpClientContext(uaaRestClientProperties, null));
	}

	@Test
	void certificatesReplaceCustomHttpClient() throws GeneralSecurityException, IOException {
		configureCertificates();
		uaaRestClientProperties.getTimeout().setConnectTimeout(Duration.ofSeconds(10));

		try (CloseableHttpClient customHttpClient = HttpClients.custom().build()) {
			Assertions.assertNotSame(customHttpClient, createFactory().createHttpClientContext(uaaRestClientProperties, customHttpClient));
		}
	}

	@Test
	void unconfiguredTimeoutsFallBackToDefault() {
		TimeoutProperties timeoutProperties = new TimeoutProperties();
		timeoutProperties.setConnectTimeout(Duration.ofSeconds(10));

		ConnectionConfig connectionConfig = UAARestClientFactory.createConnectionConfig(timeoutProperties);
		RequestConfig requestConfig = UAARestClientFactory.createRequestConfig(timeoutProperties);

		Assertions.assertEquals(Timeout.ofSeconds(10), connectionConfig.getConnectTimeout());
		Assertions.assertEquals(UAARestClientFactory.DEFAULT_TIMEOUT, connectionConfig.getSocketTimeout());
		Assertions.assertEquals(UAARestClientFactory.DEFAULT_TIMEOUT, requestConfig.getResponseTimeout());
		Assertions.assertEquals(UAARestClientFactory.DEFAULT_TIMEOUT, requestConfig.getConnectionRequestTimeout());
	}

	@Test
	void allTimeoutsAreConfigurable() {
		TimeoutProperties timeoutProperties = new TimeoutProperties();
		timeoutProperties.setConnectTimeout(Duration.ofSeconds(1));
		timeoutProperties.setSocketTimeout(Duration.ofSeconds(2));
		timeoutProperties.setResponseTimeout(Duration.ofSeconds(3));
		timeoutProperties.setConnectionRequestTimeout(Duration.ofSeconds(4));

		ConnectionConfig connectionConfig = UAARestClientFactory.createConnectionConfig(timeoutProperties);
		RequestConfig requestConfig = UAARestClientFactory.createRequestConfig(timeoutProperties);

		Assertions.assertEquals(Timeout.ofSeconds(1), connectionConfig.getConnectTimeout());
		Assertions.assertEquals(Timeout.ofSeconds(2), connectionConfig.getSocketTimeout());
		Assertions.assertEquals(Timeout.ofSeconds(3), requestConfig.getResponseTimeout());
		Assertions.assertEquals(Timeout.ofSeconds(4), requestConfig.getConnectionRequestTimeout());
	}

	@Test
	void zeroMeansInfiniteTimeout() {
		TimeoutProperties timeoutProperties = new TimeoutProperties();
		timeoutProperties.setConnectTimeout(Duration.ZERO);
		timeoutProperties.setSocketTimeout(Duration.ZERO);
		timeoutProperties.setResponseTimeout(Duration.ZERO);
		timeoutProperties.setConnectionRequestTimeout(Duration.ZERO);

		ConnectionConfig connectionConfig = UAARestClientFactory.createConnectionConfig(timeoutProperties);
		RequestConfig requestConfig = UAARestClientFactory.createRequestConfig(timeoutProperties);

		Assertions.assertTrue(connectionConfig.getConnectTimeout().isDisabled());
		Assertions.assertTrue(connectionConfig.getSocketTimeout().isDisabled());
		Assertions.assertTrue(requestConfig.getResponseTimeout().isDisabled());
		Assertions.assertTrue(requestConfig.getConnectionRequestTimeout().isDisabled());
	}

	@Test
	void allNegativeTimeoutsAreReportedAtOnce() {
		TimeoutProperties timeoutProperties = new TimeoutProperties();
		timeoutProperties.setConnectTimeout(Duration.ofSeconds(-1));
		timeoutProperties.setResponseTimeout(Duration.ofSeconds(-2));
		timeoutProperties.setSocketTimeout(Duration.ofSeconds(30));

		IllegalArgumentException exception =
			Assertions.assertThrows(IllegalArgumentException.class, () -> UAARestClientFactory.validateTimeouts(timeoutProperties));

		Assertions.assertTrue(exception.getMessage().contains("connect-timeout"), exception.getMessage());
		Assertions.assertTrue(exception.getMessage().contains("response-timeout"), exception.getMessage());
		Assertions.assertFalse(exception.getMessage().contains("socket-timeout"), exception.getMessage());
	}

	@Test
	void negativeTimeoutFailsTheFactoryCreation() {
		uaaRestClientProperties.getTimeout().setConnectTimeout(Duration.ofSeconds(-1));

		Assertions.assertThrows(IllegalArgumentException.class, this::createFactory);
	}

	private void configureCertificates() {
		CertificateProperties certificateProperties = uaaRestClientProperties.getAuthenticationConfiguration().getCertificate();
		certificateProperties.setKeyStore(KEY_STORE_PATH);
		certificateProperties.setKeyStorePassword(KEY_STORE_PASSWORD);
		certificateProperties.setTrustStore(TRUST_STORE_PATH);
		certificateProperties.setTrustStorePassword(TRUST_STORE_PASSWORD);
	}

	private UAARestClientFactory createFactory() throws GeneralSecurityException, IOException {
		try (MockedStatic<UAARestClientPropertiesResolver> mockedStatic = Mockito.mockStatic(UAARestClientPropertiesResolver.class)) {
			mockedStatic.when(() -> UAARestClientPropertiesResolver.resolve(Mockito.any())).thenReturn(uaaRestClientProperties);

			return UAARestClientFactoryBuilder
				.withConfiguration(uaaRestClientProperties)
				.withInterceptors(new ClientHttpRequestInterceptor[0])
				.withErrorHandlers(new ResponseErrorHandler[0])
				.withMessageConverters(new ArrayList<>())
				.build();
		}
	}

}
