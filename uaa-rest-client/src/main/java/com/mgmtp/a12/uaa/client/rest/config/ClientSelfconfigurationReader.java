// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.client.RestClient;

import com.mgmtp.a12.uaa.client.rest.auth.token.internal.oauth2.ClientType;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;
import com.mgmtp.a12.uaa.client.rest.config.selfconfiguration.ClientSelfconfiguration;

public class ClientSelfconfigurationReader {

	private static final Logger LOGGER = LoggerFactory.getLogger(ClientSelfconfigurationReader.class);

	public UAARestClientProperties readSelfconfiguration(String selfconfigureUrl, String baseUrl, String username,
		String password, String authenticationTypeName, String oauth2ClientSecret, ClientType oauth2ClientType, String apiKeyResource,
		String authorizationHeaderName) {
		try {
			RestClient restClient = RestClient.create();
			ClientSelfconfiguration clientSelfConfiguration = restClient.get()
				.uri(selfconfigureUrl)
				.retrieve()
				.onStatus(HttpStatusCode::isError, (request, response) -> {
					throw new RuntimeException("Unable to get selfConfiguration %s".formatted(response.getStatusCode()));
				})
				.body(ClientSelfconfiguration.class);

			LOGGER.info("Self configuration downloaded: {}", clientSelfConfiguration);
			return UAARestClientPropertiesBuilder.with(clientSelfConfiguration)
				.withBaseUrl(baseUrl)
				.withUsername(username)
				.withPassword(password)
				.withAuthenticationType(authenticationTypeName)
				.withOauth2ClientSecret(oauth2ClientSecret)
				.withOauth2ClientType(oauth2ClientType)
				.withAPIKeyResource(apiKeyResource)
				.withAuthorizationHeaderName(authorizationHeaderName)
				.build();
		} catch (Exception e) {
			throw new RuntimeException("Unable to selfConfigure", e);
		}
	}

}
