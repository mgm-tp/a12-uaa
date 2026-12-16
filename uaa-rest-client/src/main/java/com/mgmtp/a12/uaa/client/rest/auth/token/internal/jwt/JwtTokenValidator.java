// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.token.internal.jwt;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import com.mgmtp.a12.connector.rest.UrlBuilderSupport;
import com.mgmtp.a12.uaa.client.rest.auth.TokenValidator;

public class JwtTokenValidator implements TokenValidator {

	private static final Logger LOGGER = LoggerFactory.getLogger(JwtTokenValidator.class);

	private static final String CONTEXT = "uaa-authentication";
	private static final String ENDPOINT_TOKEN_VALID = "tokenValid";

	private RestClient restClient = RestClient.create();
	private UrlBuilderSupport urlBuilderSupport;

	public JwtTokenValidator(String baseUrl) {
		this.urlBuilderSupport = UrlBuilderSupport.withBaseUrl(baseUrl, CONTEXT);
	}

	@Override
	public boolean isTokenValid(String token) {
		String url = urlBuilderSupport.createBuilder().pathSegment(ENDPOINT_TOKEN_VALID).toUriString();
		try {
			restClient.post()
				.uri(url)
				.body(token)
				.retrieve()
				.toBodilessEntity();
			LOGGER.info("JWT Authentication token is valid");
			return true;
		} catch (HttpClientErrorException e) {
			LOGGER.info("JWT Authentication token is invalid");
		}
		return false;
	}

}
