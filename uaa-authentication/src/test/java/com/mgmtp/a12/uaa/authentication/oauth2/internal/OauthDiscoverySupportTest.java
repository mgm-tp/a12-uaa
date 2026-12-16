// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.oauth2.internal;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationProperties.Oauth2Properties;
import com.mgmtp.a12.uaa.authentication.AuthenticationProperties.Oauth2Properties.ResourceServer.Tenant;

class OauthDiscoverySupportTest {

	private AuthenticationProperties propertiesWith(List<String> explicitAuthServers, String... issuerUris) {
		AuthenticationProperties properties = new AuthenticationProperties();
		Oauth2Properties oauth2 = new Oauth2Properties();
		properties.setOauth2(oauth2);
		oauth2.getOauthDiscovery().setAuthorizationServers(explicitAuthServers);
		for (String issuer : issuerUris) {
			Tenant tenant = new Tenant();
			tenant.getJwt().setIssuerUri(issuer);
			oauth2.getResourceserver().getTenants().add(tenant);
		}
		return properties;
	}

	@Test
	void derivesDistinctIssuersFromTenants() {
		AuthenticationProperties properties = propertiesWith(null,
			"https://kc/realms/a12", "https://kc/realms/a12", "https://kc/realms/other");

		Assertions.assertEquals(
			List.of("https://kc/realms/a12", "https://kc/realms/other"),
			OauthDiscoverySupport.resolveAuthorizationServers(properties, null));
	}

	@Test
	void explicitAuthorizationServersWin() {
		AuthenticationProperties properties = propertiesWith(
			Arrays.asList("https://explicit/as"), "https://kc/realms/a12");

		Assertions.assertEquals(
			List.of("https://explicit/as"),
			OauthDiscoverySupport.resolveAuthorizationServers(properties, "https://kc/realms/spring"));
	}

	@Test
	void includesSpringStandardIssuerUri() {
		AuthenticationProperties properties = propertiesWith(null, "https://kc/realms/a12");

		Assertions.assertEquals(
			List.of("https://kc/realms/a12", "https://kc/realms/spring"),
			OauthDiscoverySupport.resolveAuthorizationServers(properties, "https://kc/realms/spring"));
	}

	@Test
	void emptyWhenNoIssuersAndNoExplicit() {
		AuthenticationProperties properties = propertiesWith(null);
		Assertions.assertTrue(OauthDiscoverySupport.resolveAuthorizationServers(properties, null).isEmpty());
	}
}
