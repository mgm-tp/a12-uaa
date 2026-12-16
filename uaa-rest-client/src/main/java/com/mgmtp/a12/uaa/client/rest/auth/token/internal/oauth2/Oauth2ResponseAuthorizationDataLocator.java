// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.token.internal.oauth2;

import org.htmlunit.Page;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.internal.locator.AuthorizationDataLocator;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;
import com.mgmtp.a12.uaa.client.rest.config.properties.OidcProperties;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientAuthenticationProperties;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

public class Oauth2ResponseAuthorizationDataLocator implements AuthorizationDataLocator<Page> {

	private final UAARestClientAuthenticationProperties restClientAuthenticationProperties;

	private ObjectMapper mapper = new ObjectMapper();

	public Oauth2ResponseAuthorizationDataLocator(UAARestClientAuthenticationProperties restClientAuthenticationProperties) {
		this.restClientAuthenticationProperties = restClientAuthenticationProperties;
	}

	@Override
	public AuthorizationData convert(Page page) {
		String response = page.getWebResponse().getContentAsString();
		try {
			TokenResponse tokenResponse = mapper.readValue(response, TokenResponse.class);
			TokenType tokenType = TokenType.fromTypeName(tokenResponse.getTokenType())
				.orElseThrow(() -> new IllegalStateException("Wrong token type received %s".formatted(tokenResponse.getTokenType())));

			AuthorizationData data =
				new AuthorizationData(tokenResponse.getAccessToken(), tokenType, null, tokenResponse.getExpiresIn() - getTokenRenewThresholdInSeconds());
			data.setRefreshToken(tokenResponse.getRefreshToken());
			data.setOauth2IdToken(tokenResponse.getIdToken());
			return data;
		} catch (JacksonException e) {
			throw new IllegalStateException("Unable to convert token response", e);
		}
	}

	private Integer getTokenRenewThresholdInSeconds() {
		OidcProperties oidcProperties = restClientAuthenticationProperties.getOidc();
		return oidcProperties.getClientType() == ClientType.CONFIDENTIAL ?
			oidcProperties.getConfidentialClient().getTokenRenewThresholdInSeconds() :
			oidcProperties.getPublicClient().getTokenRenewThresholdInSeconds();
	}

}
