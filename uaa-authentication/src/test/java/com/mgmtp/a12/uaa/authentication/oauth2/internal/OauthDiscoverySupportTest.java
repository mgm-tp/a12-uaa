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
