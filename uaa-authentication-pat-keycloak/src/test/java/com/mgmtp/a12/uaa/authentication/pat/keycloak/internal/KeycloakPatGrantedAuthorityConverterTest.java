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
 * THIS SOFTWARE IS PROVIDED "AS IS" AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
package com.mgmtp.a12.uaa.authentication.pat.keycloak.internal;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.security.core.GrantedAuthority;

import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakPatProperties;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserLoader;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserRecord;
import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class KeycloakPatGrantedAuthorityConverterTest {

	private static final String CACHE_NAME = "keycloakUserRecordCache";

	@Mock
	private KeycloakUserLoader userLoader;

	@Mock
	private AbstractExtendedPrincipal<?> principal;

	/**
	 * This is what makes a token follow role changes: the token carries no authority of its own, so the realm decides on
	 * every request whose cache entry has expired.
	 */
	@Test
	void resolvesTheCurrentRealmRoles() {
		Mockito.when(userLoader.load("admin")).thenReturn(user(List.of("Manager", "Reviewer")));

		List<String> authorities = names(converter(new KeycloakPatProperties(), noCache()).convert(record()));

		Assertions.assertEquals(List.of("Manager", "Reviewer"), authorities);
	}

	@Test
	void appliesTheConfiguredAuthorityPrefix() {
		KeycloakPatProperties properties = new KeycloakPatProperties();
		properties.setAuthorityPrefix("ROLE_");
		Mockito.when(userLoader.load("admin")).thenReturn(user(List.of("Manager")));

		List<String> authorities = names(converter(properties, noCache()).convert(record()));

		Assertions.assertEquals(List.of("ROLE_Manager"), authorities);
	}

	@Test
	void deduplicatesRolesThatCollideAfterPrefixing() {
		Mockito.when(userLoader.load("admin")).thenReturn(user(List.of("Manager", "Manager")));

		List<String> authorities = names(converter(new KeycloakPatProperties(), noCache()).convert(record()));

		Assertions.assertEquals(List.of("Manager"), authorities);
	}

	/**
	 * An unknown user yields no authority rather than an exception. The account check itself belongs to
	 * {@link KeycloakPatPrincipalConverter} — an empty authority set alone would still pass every endpoint that requires
	 * nothing but an authenticated user.
	 */
	@Test
	void resolvesAnUnknownUserToNoAuthorities() {
		Mockito.when(userLoader.load("admin")).thenReturn(KeycloakUserRecord.UNKNOWN);

		Assertions.assertTrue(converter(new KeycloakPatProperties(), noCache()).convert(record()).isEmpty());
	}

	@Test
	void asksTheAdminApiOnceWhenNoCacheIsConfigured() {
		Mockito.when(userLoader.load("admin")).thenReturn(user(List.of("Manager")));
		KeycloakPatGrantedAuthorityConverter converter = converter(new KeycloakPatProperties(), noCache());

		converter.convert(record());
		converter.convert(record());

		Mockito.verify(userLoader, Mockito.times(2)).load("admin");
	}

	/**
	 * The cache is shared with {@link KeycloakPatPropertyExtractor} on purpose: one PAT request costs one Admin API
	 * round-trip per username, no matter how many SPI implementations read the user.
	 */
	@Test
	void sharesOneCacheEntryWithThePropertyExtractor() {
		Mockito.when(userLoader.load("admin")).thenReturn(user(List.of("Manager")));
		KeycloakUserRecordCache cache =
				new KeycloakUserRecordCache(new ConcurrentMapCacheManager(CACHE_NAME), CACHE_NAME);
		PatTokenRecord record = record();

		converter(new KeycloakPatProperties(), cache).convert(record);
		String attribute = new KeycloakPatPropertyExtractor(cache, userLoader)
				.extractProperty(principal, record, "nationality");

		Assertions.assertEquals("GB", attribute);
		Mockito.verify(userLoader, Mockito.times(1)).load("admin");
	}

	private KeycloakPatGrantedAuthorityConverter converter(KeycloakPatProperties properties,
			KeycloakUserRecordCache cache) {
		return new KeycloakPatGrantedAuthorityConverter(cache, userLoader, properties);
	}

	private static KeycloakUserRecordCache noCache() {
		return new KeycloakUserRecordCache(null, CACHE_NAME);
	}

	private static List<String> names(java.util.Collection<? extends GrantedAuthority> authorities) {
		return authorities.stream().map(GrantedAuthority::getAuthority).toList();
	}

	private static KeycloakUserRecord user(List<String> roles) {
		return new KeycloakUserRecord("user-admin", true, roles, Map.of("nationality", List.of("GB")));
	}

	private static PatTokenRecord record() {
		return new PatTokenRecord("tokenId", "$2a$10$hash", "admin", "my MCP client",
				Instant.now().minus(Duration.ofDays(1)), Instant.now().plus(Duration.ofDays(29)));
	}
}
