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
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authentication.pat.PatGrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserLoader;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserRecord;
import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalProcessor;

/**
 * The converter is what makes a disabled or deleted realm user stop authenticating: the token itself carries no account
 * state, so without this step every token of that user would keep working.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class KeycloakPatPrincipalConverterTest {

	private static final String CACHE_NAME = "keycloakUserRecordCache";

	@Mock
	private PrincipalProcessor principalProcessor;

	@Mock
	private KeycloakUserLoader userLoader;

	@Mock
	private AbstractExtendedPrincipal<?> principal;

	@Test
	void buildsThePrincipalForAnEnabledUser() {
		Mockito.when(userLoader.load("admin")).thenReturn(user(true));
		Mockito.doReturn(principal).when(principalProcessor).createPrincipal(Mockito.any(), Mockito.any(),
				Mockito.any());
		PatTokenRecord record = record();

		UserDetails created = converter().convert(record);

		Assertions.assertSame(principal, created);
		Mockito.verify(principalProcessor).createPrincipal(Mockito.eq("admin"), Mockito.any(), Mockito.eq(record));
	}

	/**
	 * Rejecting rather than returning a disabled principal is not a choice of style: Spring's {@code User.enabled} is
	 * final, so a principal cannot be built disabled. Rejecting also saves the principal construction entirely.
	 */
	@Test
	void rejectsADisabledUserBeforeBuildingAPrincipal() {
		Mockito.when(userLoader.load("admin")).thenReturn(user(false));

		Assertions.assertThrows(DisabledException.class, () -> converter().convert(record()));
		Mockito.verify(principalProcessor, Mockito.never()).createPrincipal(Mockito.any(), Mockito.any(),
				Mockito.any());
	}

	/**
	 * A token whose owner no longer exists in the realm must not authenticate — and the roles are no answer to that
	 * question, since an endpoint requiring nothing but an authenticated user would still be open with an empty authority
	 * set.
	 */
	@Test
	void rejectsATokenWhoseOwnerNoLongerExists() {
		Mockito.when(userLoader.load("admin")).thenReturn(KeycloakUserRecord.UNKNOWN);

		Assertions.assertThrows(DisabledException.class, () -> converter().convert(record()));
		Mockito.verify(principalProcessor, Mockito.never()).createPrincipal(Mockito.any(), Mockito.any(),
				Mockito.any());
	}

	/**
	 * The status check reads through the shared cache, so it costs no Admin API round-trip of its own once the authority
	 * converter or the property extractor loaded the same user in the same request.
	 */
	@Test
	void readsTheUserThroughTheSharedCache() {
		KeycloakUserRecordCache cache =
				new KeycloakUserRecordCache(new ConcurrentMapCacheManager(CACHE_NAME), CACHE_NAME);
		Mockito.when(userLoader.load("admin")).thenReturn(user(true));
		Mockito.doReturn(principal).when(principalProcessor).createPrincipal(Mockito.any(), Mockito.any(),
				Mockito.any());
		KeycloakPatPrincipalConverter converter =
				new KeycloakPatPrincipalConverter(principalProcessor, Optional.empty(), cache, userLoader);

		converter.convert(record());
		converter.convert(record());

		Mockito.verify(userLoader, Mockito.times(1)).load("admin");
	}

	private KeycloakPatPrincipalConverter converter() {
		return new KeycloakPatPrincipalConverter(principalProcessor, Optional.<PatGrantedAuthorityConverter>empty(),
				new KeycloakUserRecordCache(null, CACHE_NAME), userLoader);
	}

	private static KeycloakUserRecord user(boolean enabled) {
		return new KeycloakUserRecord("user-admin", enabled, List.of("Manager"), Map.of());
	}

	private static PatTokenRecord record() {
		return new PatTokenRecord("tokenId", "$2a$10$hash", "admin", "my MCP client",
				Instant.now().minus(Duration.ofDays(1)), Instant.now().plus(Duration.ofDays(29)));
	}
}
