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
 * 1. Open-Source License - EUPL v1.2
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
 * THIS SOFTWARE IS PROVIDED "AS IS" AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
package com.mgmtp.a12.uaa.client.rest.auth.token.internal.oauth2;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import com.mgmtp.a12.uaa.client.rest.auth.TokenValidator;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.URLUtils;
import com.mgmtp.a12.uaa.client.rest.config.properties.OidcProperties;

public class Oauth2TokenValidator implements TokenValidator {

	private static final String KEY_AUTHORIZATION = "Authorization";
	private static final Logger LOGGER = LoggerFactory.getLogger(Oauth2TokenValidator.class);

	private OidcProperties.BaseOauth2ClientTypeProperties baseOauth2ClientType;
	private String TOKEN_RELATIVE_URL = "userinfo";
	private RestTemplate restTemplate = new RestTemplate();

	public Oauth2TokenValidator(OidcProperties.BaseOauth2ClientTypeProperties baseOauth2ClientType) {
		this.baseOauth2ClientType = baseOauth2ClientType;
	}

	@Override
	public boolean isTokenValid(String token) {
		String tokenValidUrl = URLUtils.getFullUrl(URLUtils.getIdpBaseUrl(baseOauth2ClientType), TOKEN_RELATIVE_URL);

		HttpHeaders headers = new HttpHeaders();
		headers.add(KEY_AUTHORIZATION, "%s %s".formatted(TokenType.BEARER.getTypeName(), token));

		HttpEntity<String> request = new HttpEntity<>(headers);

		try {
			restTemplate.exchange(tokenValidUrl, HttpMethod.GET, request, String.class);
			LOGGER.info("OAUTH2 Authentication token is valid");
			return true;
		} catch (HttpClientErrorException e) {
			LOGGER.info("OAUTH2 Authentication token is INVALID");
		}
		return false;
	}
}
