// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.token.internal.oauth2;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.mgmtp.a12.uaa.client.rest.auth.token.internal.URLUtils;
import com.mgmtp.a12.uaa.client.rest.config.common.UrlProperty;
import com.mgmtp.a12.uaa.client.rest.config.properties.OidcProperties;

public class Oauth2UtilsTest {

	private OidcProperties.ConfidentialClientProperties confidentialClientProperties;

	@BeforeEach
	void setUp() {
		confidentialClientProperties = new OidcProperties.ConfidentialClientProperties();
		confidentialClientProperties.setClientId("clientIdTest");
		confidentialClientProperties.setRealmName("realmNameTest");
		confidentialClientProperties.setIdpBase(new UrlProperty("http://localhost:9090"));
		confidentialClientProperties.setClientSecret("secret");
	}

	@Test
	void getBaseUrlTest() {
		String baseUrl = URLUtils.getIdpBaseUrl(confidentialClientProperties);
		Assertions.assertEquals("http://localhost:9090/realms/realmNameTest/protocol/openid-connect", baseUrl);
	}

}