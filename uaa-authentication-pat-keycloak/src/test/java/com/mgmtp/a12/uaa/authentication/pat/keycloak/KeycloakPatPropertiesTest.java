// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.keycloak;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class KeycloakPatPropertiesTest {

	/**
	 * The admin client authenticates through the built-in public {@code admin-cli} client with the password grant, so no
	 * client registration and <strong>no client secret</strong> exist anywhere in the configuration. A binding for one
	 * would invite a deployment to put a secret into a properties file, which is exactly what this arrangement avoids.
	 */
	@Test
	void bindsNoClientSecret() {
		List<String> properties = Arrays.stream(KeycloakPatProperties.class.getDeclaredMethods())
				.map(Method::getName)
				.filter(name -> name.startsWith("get") || name.startsWith("set"))
				.map(name -> name.substring(3).toLowerCase())
				.distinct()
				.toList();

		Assertions.assertFalse(properties.contains("clientsecret"));
		Assertions.assertFalse(properties.contains("secret"));
		Assertions.assertFalse(properties.contains("clientid"),
				"the client id is the constant admin-cli, not a bindable property");
	}

	@Test
	void usesTheBuiltInAdminCliClient() {
		Assertions.assertEquals("admin-cli", KeycloakPatProperties.ADMIN_CLI_CLIENT_ID);
	}

	/**
	 * The prefix is what {@code @ConditionalOnProperty} in the auto-configuration matches on, and the example profile
	 * writes it out in full — a change here would silently leave the artifact dormant.
	 */
	@Test
	void keepsTheDocumentedPropertyPrefix() {
		Assertions.assertEquals("mgmtp.a12.uaa.authentication.pat.keycloak", KeycloakPatProperties.PREFIX);
	}

	@Test
	void defaultsToNoAuthorityPrefixAndTheDocumentedCacheName() {
		KeycloakPatProperties properties = new KeycloakPatProperties();

		Assertions.assertEquals("", properties.getAuthorityPrefix(),
				"realm role names reach the authorization definitions unchanged by default");
		Assertions.assertEquals("keycloakUserRecordCache", properties.getUserRecordCacheName());
	}
}
