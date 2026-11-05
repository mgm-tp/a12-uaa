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
package com.mgmtp.a12.uaa.authentication.autoconfigure;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.StandardEnvironment;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationProperties.Oauth2Properties;
import com.mgmtp.a12.uaa.authentication.AuthenticationProperties.Oauth2Properties.ResourceServer.Tenant;

class Oauth2DiscoveryAudienceValidationTest {

	private Oauth2SecurityAutoConfiguration configWith(boolean discoveryEnabled, Tenant... tenants) throws Exception {
		AuthenticationProperties properties = new AuthenticationProperties();
		Oauth2Properties oauth2 = new Oauth2Properties();
		properties.setOauth2(oauth2);
		oauth2.getOauthDiscovery().setEnabled(discoveryEnabled);
		for (Tenant tenant : tenants) {
			oauth2.getResourceserver().getTenants().add(tenant);
		}
		Oauth2SecurityAutoConfiguration config = new Oauth2SecurityAutoConfiguration();
		setField(config, "authenticationProperties", properties);
		setField(config, "environment", new StandardEnvironment());
		return config;
	}

	private void setField(Object target, String name, Object value) throws Exception {
		Field field = Oauth2SecurityAutoConfiguration.class.getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}

	private Tenant jwtTenant(String issuerUri, String jwkSetUri, List<String> audiences) {
		Tenant tenant = new Tenant();
		tenant.getJwt().setIssuerUri(issuerUri);
		tenant.getJwt().setJwkSetUri(jwkSetUri);
		tenant.getJwt().setAudiences(audiences);
		return tenant;
	}

	@Test
	void noWarningsWhenDiscoveryDisabled() throws Exception {
		Oauth2SecurityAutoConfiguration config = configWith(false,
			jwtTenant(null, "https://kc/certs", null)); // gaps, but discovery off
		Assertions.assertTrue(config.collectTokenBindingWarnings().isEmpty());
	}

	@Test
	void warnsWhenAudienceMissing() throws Exception {
		Oauth2SecurityAutoConfiguration config = configWith(true,
			jwtTenant("https://kc/realms/a12", "https://kc/certs", null));
		List<String> warnings = config.collectTokenBindingWarnings();
		Assertions.assertEquals(1, warnings.size());
		Assertions.assertTrue(warnings.get(0).contains("no 'audiences'"), warnings.get(0));
	}

	@Test
	void warnsWhenIssuerMissing() throws Exception {
		Oauth2SecurityAutoConfiguration config = configWith(true,
			jwtTenant(null, "https://kc/certs", Arrays.asList("https://app.example.com")));
		List<String> warnings = config.collectTokenBindingWarnings();
		Assertions.assertEquals(1, warnings.size());
		Assertions.assertTrue(warnings.get(0).contains("no 'issuer-uri'"), warnings.get(0));
	}

	@Test
	void noWarningsWhenFullyBound() throws Exception {
		Oauth2SecurityAutoConfiguration config = configWith(true,
			jwtTenant("https://kc/realms/a12", "https://kc/certs", Arrays.asList("https://app.example.com")));
		Assertions.assertTrue(config.collectTokenBindingWarnings().isEmpty());
	}

	@Test
	void skipsOpaqueOnlyTenant() throws Exception {
		Tenant opaque = new Tenant();
		opaque.getOpaquetoken().setIntrospectionUri("https://kc/introspect");
		opaque.getOpaquetoken().setClientId("id");
		opaque.getOpaquetoken().setClientSecret("secret");
		Oauth2SecurityAutoConfiguration config = configWith(true, opaque);
		Assertions.assertTrue(config.collectTokenBindingWarnings().isEmpty());
	}
}
