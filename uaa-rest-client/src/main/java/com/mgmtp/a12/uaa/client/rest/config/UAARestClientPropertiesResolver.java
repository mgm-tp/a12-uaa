// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mgmtp.a12.uaa.client.rest.auth.token.internal.oauth2.ClientType;
import com.mgmtp.a12.uaa.client.rest.config.common.UrlProperty;
import com.mgmtp.a12.uaa.client.rest.config.properties.OidcProperties;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientAuthenticationProperties;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;

/**
 * Resolve proper client properties. Either load properties from self configuration URL or keep initial properties.
 */
public class UAARestClientPropertiesResolver {

	private static final Logger LOGGER = LoggerFactory.getLogger(UAARestClientPropertiesResolver.class);

	public static UAARestClientProperties resolve(UAARestClientProperties uaaRestClientProperties) {
		LOGGER.info("Resolve properties for: " + uaaRestClientProperties.getAuthenticationType());
		UAARestClientProperties finalRestClientProperties = uaaRestClientProperties;

		UrlProperty selfConfiguration = uaaRestClientProperties.getSelfconfiguration();
		if (selfConfiguration != null && StringUtils.isNotBlank(selfConfiguration.getUrl())) {
			String username = null;
			String password = null;
			String oauth2ClientSecret = null;
			ClientType oauth2ClientType = null;

			UAARestClientAuthenticationProperties authenticationConfiguration = uaaRestClientProperties.getAuthenticationConfiguration();
			if (authenticationConfiguration != null) {
				username = authenticationConfiguration.getUsername();
				password = authenticationConfiguration.getPassword();

				OidcProperties oidcProperties = authenticationConfiguration.getOidc();
				if (oidcProperties != null) {
					oauth2ClientType = oidcProperties.getClientType();
					oauth2ClientSecret = oidcProperties.getConfidentialClient() != null ? oidcProperties.getConfidentialClient().getClientSecret() : null;
				}
			}

			ClientSelfconfigurationReader reader = new ClientSelfconfigurationReader();
			finalRestClientProperties = reader.readSelfconfiguration(
				selfConfiguration.getUrl(),
				null,
				username,
				password,
				uaaRestClientProperties.getAuthenticationType().name(),
				oauth2ClientSecret,
				oauth2ClientType,
				uaaRestClientProperties.getApiKeyResource(),
				uaaRestClientProperties.getAuthorizationHeaderName());

			// the self configuration of the server does not know about the HTTP timeouts, they stay a local configuration
			finalRestClientProperties.setTimeout(uaaRestClientProperties.getTimeout());
		}

		return finalRestClientProperties;
	}

}
