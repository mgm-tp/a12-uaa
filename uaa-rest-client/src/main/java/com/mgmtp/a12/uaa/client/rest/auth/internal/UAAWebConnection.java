// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.http.HttpClient;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.htmlunit.WebConnection;
import org.htmlunit.WebRequest;
import org.htmlunit.WebResponse;
import org.htmlunit.WebResponseData;
import org.htmlunit.util.NameValuePair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

class UAAWebConnection implements WebConnection {

	private static final Logger LOGGER = LoggerFactory.getLogger(UAAWebConnection.class);

	private final RestClient restClient;

	public UAAWebConnection() {
		HttpClient httpClient = HttpClient.newBuilder()
			.followRedirects(HttpClient.Redirect.NEVER)
			.build();
		JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
		restClient = RestClient.builder()
			.requestFactory(requestFactory)
			.defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
				// Pass all errors through without throwing exceptions
			})
			.build();
	}

	@Override
	public WebResponse getResponse(WebRequest webRequest) throws IOException {
		URL url = webRequest.getUrl();
		HttpHeaders headers = new HttpHeaders();
		webRequest.getAdditionalHeaders().entrySet().stream()
			.forEach(entry -> headers.putIfAbsent(entry.getKey(), Arrays.asList(entry.getValue())));

		HttpMethod httpMethod = HttpMethod.valueOf(webRequest.getHttpMethod().name());

		Object body = null;
		if ((HttpMethod.POST == httpMethod) || (HttpMethod.PUT == httpMethod)) {
			if (webRequest.getRequestBody() != null) {
				body = webRequest.getRequestBody();
			} else {
				MultiValueMap<String, String> requestParams = new LinkedMultiValueMap<>();
				webRequest.getParameters().stream()
					.forEach(parameter -> requestParams.add(parameter.getName(), parameter.getValue()));
				body = requestParams;
			}
		}

		try {
			URI uri = url.toURI();
			// Header values and the payload may carry credentials (password, client secret, refresh token, cookies), so they are never logged
			LOGGER.debug("Connecting to server URL=[{}], ContentType=[{}], AdditionalHeaderNames=[{}], Method=[{}]",
				url, headers.getContentType(), webRequest.getAdditionalHeaders().keySet(), httpMethod);

			final Object requestBody = body;
			ResponseEntity<String> responseEntity = restClient.method(httpMethod)
				.uri(uri)
				.headers(httpHeaders -> httpHeaders.addAll(headers))
				.body(requestBody != null ? requestBody : "")
				.retrieve()
				.toEntity(String.class);

			String responseBody = Optional.ofNullable(responseEntity.getBody()).orElse("");
			List<NameValuePair> htmlUnitHeaders = responseEntity.getHeaders().toSingleValueMap().entrySet().stream()
				.map(entry -> new NameValuePair(entry.getKey(), entry.getValue()))
				.collect(Collectors.toList());
			WebResponseData responseData = new WebResponseData(responseBody.getBytes(),
				responseEntity.getStatusCode().value(), "NONE", htmlUnitHeaders);
			return new WebResponse(responseData, webRequest, System.currentTimeMillis());
		} catch (RestClientException | URISyntaxException e) {
			LOGGER.error("Unable to process request ", e);
		}
		return null;
	}

	@Override
	public void close() throws IOException {
		//nothing needed
	}

}
