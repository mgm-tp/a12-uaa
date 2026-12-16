// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.token.internal.oauth2;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import com.mgmtp.a12.uaa.client.rest.auth.TokenValidator;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.URLUtils;
import com.mgmtp.a12.uaa.client.rest.config.properties.OidcProperties;

public class Oauth2TokenValidator implements TokenValidator {

	private static final String KEY_AUTHORIZATION = "Authorization";
	private static final Logger LOGGER = LoggerFactory.getLogger(Oauth2TokenValidator.class);

	private OidcProperties.BaseOauth2ClientTypeProperties baseOauth2ClientType;
	private String TOKEN_RELATIVE_URL = "userinfo";
	private RestClient restClient = RestClient.create();

	public Oauth2TokenValidator(OidcProperties.BaseOauth2ClientTypeProperties baseOauth2ClientType) {
		this.baseOauth2ClientType = baseOauth2ClientType;
	}

	@Override
	public boolean isTokenValid(String token) {
		String tokenValidUrl = URLUtils.getFullUrl(URLUtils.getIdpBaseUrl(baseOauth2ClientType), TOKEN_RELATIVE_URL);

		try {
			restClient.get()
				.uri(tokenValidUrl)
				.header(KEY_AUTHORIZATION, "%s %s".formatted(TokenType.BEARER.getTypeName(), token))
				.retrieve()
				.toBodilessEntity();
			LOGGER.info("OAUTH2 Authentication token is valid");
			return true;
		} catch (HttpClientErrorException e) {
			LOGGER.info("OAUTH2 Authentication token is INVALID");
		}
		return false;
	}
}
