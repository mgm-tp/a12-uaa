// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;
import com.mgmtp.a12.uaa.client.rest.config.selfconfiguration.ClientSelfconfiguration;
import com.mgmtp.a12.uaa.client.rest.config.selfconfiguration.OidcConfiguration;
import com.mgmtp.a12.uaa.client.rest.config.selfconfiguration.SsoConfiguration;
import com.mgmtp.a12.uaa.client.rest.config.selfconfiguration.TokenConfiguration;

public class UAARestClientPropertiesBuilderTest {

	private static final String BASE_URL = "http://localhost:8080";

	private ClientSelfconfiguration clientSelfconfiguration;

	@BeforeEach
	void setUp() {
		clientSelfconfiguration = new ClientSelfconfiguration();
		clientSelfconfiguration.setApplicationBaseUrl(BASE_URL);
		clientSelfconfiguration.setUaaBaseUrl(BASE_URL);
		clientSelfconfiguration.setExcludedDelegatedContexts(new String[] { "/api" });
		OidcConfiguration oidcConfiguration = new OidcConfiguration();
		oidcConfiguration.setTokenType(TokenType.BEARER);
		SsoConfiguration ssoConfiguration = new SsoConfiguration();
		ssoConfiguration.setUsernameXpath("//input[@name='username']");
		ssoConfiguration.setPasswordXpath("//input[@name='password']");
		ssoConfiguration.setLoginButtonXpath("//button[@name='login']");

		OidcConfiguration.PublicClientConfiguration publicClientProperties = new OidcConfiguration.PublicClientConfiguration();
		publicClientProperties.setClientId("clientIdTest");
		publicClientProperties.setRealmName("realmNameTest");
		publicClientProperties.setIdpBaseUrl("http://localhost:9090");
		publicClientProperties.setTokenRenewThresholdInSeconds(60);

		publicClientProperties.setSsoConfiguration(ssoConfiguration);
		publicClientProperties.setLoginRedirectRelativeUrl("/auth");
		publicClientProperties.setTokenExchangeRelativeUrl("/token");
		publicClientProperties.setLoginRedirectRelativeUrl("/callback");
		oidcConfiguration.setPublicClient(publicClientProperties);
		clientSelfconfiguration.setOidc(oidcConfiguration);

		TokenConfiguration oauth2Token = new TokenConfiguration();
		oauth2Token.setTokenType(TokenType.BEARER);
		oauth2Token.setAuthorizationHeaderName("Authorization");
		List<TokenConfiguration> tokenConfigurations = new ArrayList<>();
		tokenConfigurations.add(oauth2Token);
		clientSelfconfiguration.setTokens(tokenConfigurations);
	}

	@Test
	void buildTest() {
		UAARestClientProperties uaaRestClientProperties = UAARestClientPropertiesBuilder.with(clientSelfconfiguration)
			.withBaseUrl(BASE_URL)
			.withUsername("admin")
			.withPassword("admin")
			.withAuthenticationType(AuthenticationType.OAUTH2.name())
			.withExcludedContexts(clientSelfconfiguration.getExcludedDelegatedContexts())
			.build();

		Assertions.assertEquals(BASE_URL, uaaRestClientProperties.getUaaBase().getUrl());
		Assertions.assertEquals("admin", uaaRestClientProperties.getAuthenticationConfiguration().getUsername());
		Assertions.assertEquals("admin", uaaRestClientProperties.getAuthenticationConfiguration().getPassword());
		Assertions.assertEquals(clientSelfconfiguration.getOidc().getPublicClient().getSsoConfiguration().getPasswordXpath(),
			uaaRestClientProperties.getAuthenticationConfiguration().getOidc().getPublicClient().getSsoConfiguration().getPasswordXpath());
	}

}