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
package com.mgmtp.a12.uaa.authentication.pat.internal;

import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.mgmtp.a12.uaa.authentication.pat.PatAuthentication;
import com.mgmtp.a12.uaa.authentication.pat.PatConverter;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;
import com.mgmtp.a12.uaa.authentication.pat.PatVerificationCheck;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PatAuthenticationProviderTest {

	private static final String RAW_TOKEN = "uaapat_tokenId_theSecret";

	private static final Duration THROTTLE = Duration.ofMinutes(5);

	@Mock
	private PatTokenStore tokenStore;

	@Mock
	private PatConverter patConverter;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private PatVerificationCheck verificationCheck;

	private PatTokenRecord record;

	@BeforeEach
	void setUp() {
		record = new PatTokenRecord("tokenId", "$2a$10$hash", "admin", "my MCP client",
				Instant.now().minus(Duration.ofDays(1)), Instant.now().plus(Duration.ofDays(29)));
		Mockito.when(tokenStore.findById("tokenId")).thenReturn(Optional.of(record));
		Mockito.when(passwordEncoder.matches("theSecret", "$2a$10$hash")).thenReturn(true);
		Mockito.when(patConverter.convert(Mockito.any())).thenReturn(enabledPrincipal());
	}

	@AfterEach
	void clearRequestContext() {
		RequestContextHolder.resetRequestAttributes();
	}

	@Test
	void authenticatesAValidToken() {
		Authentication authentication = provider(List.of()).authenticate(new PatAuthenticationToken(RAW_TOKEN));

		Assertions.assertInstanceOf(PatAuthentication.class, authentication);
		PatAuthentication pat = (PatAuthentication) authentication;
		Assertions.assertTrue(pat.isAuthenticated());
		Assertions.assertEquals("tokenId", pat.getTokenId());
		Assertions.assertEquals("admin", ((UserDetails) pat.getPrincipal()).getUsername());
		Assertions.assertTrue(pat.getAuthorities().contains(new SimpleGrantedAuthority("Manager")));
	}

	@Test
	void rejectsAMalformedToken() {
		Assertions.assertThrows(BadCredentialsException.class,
				() -> provider(List.of()).authenticate(new PatAuthenticationToken("not-a-pat")));
		Mockito.verify(tokenStore, Mockito.never()).findById(Mockito.any());
	}

	@Test
	void rejectsAnUnknownTokenId() {
		Mockito.when(tokenStore.findById("tokenId")).thenReturn(Optional.empty());

		Assertions.assertThrows(BadCredentialsException.class,
				() -> provider(List.of()).authenticate(new PatAuthenticationToken(RAW_TOKEN)));
		Mockito.verify(passwordEncoder, Mockito.never()).matches(Mockito.any(), Mockito.any());
	}

	@Test
	void rejectsAWrongSecret() {
		Mockito.when(passwordEncoder.matches("theSecret", "$2a$10$hash")).thenReturn(false);

		Assertions.assertThrows(BadCredentialsException.class,
				() -> provider(List.of()).authenticate(new PatAuthenticationToken(RAW_TOKEN)));
		Mockito.verify(patConverter, Mockito.never()).convert(Mockito.any());
	}

	@Test
	void rejectsARevokedToken() {
		record.setRevoked(true);
		record.setRevokedAt(Instant.now());

		Assertions.assertThrows(BadCredentialsException.class,
				() -> provider(List.of()).authenticate(new PatAuthenticationToken(RAW_TOKEN)));
		Mockito.verify(patConverter, Mockito.never()).convert(Mockito.any());
	}

	@Test
	void rejectsAnExpiredToken() {
		record.setExpiresAt(Instant.now().minus(Duration.ofSeconds(1)));

		Assertions.assertThrows(BadCredentialsException.class,
				() -> provider(List.of()).authenticate(new PatAuthenticationToken(RAW_TOKEN)));
		Mockito.verify(patConverter, Mockito.never()).convert(Mockito.any());
	}

	@Test
	void rejectsADisabledPrincipal() {
		Mockito.when(patConverter.convert(Mockito.any())).thenReturn(principal(false, true));

		Assertions.assertThrows(DisabledException.class,
				() -> provider(List.of()).authenticate(new PatAuthenticationToken(RAW_TOKEN)));
	}

	@Test
	void rejectsALockedPrincipal() {
		Mockito.when(patConverter.convert(Mockito.any())).thenReturn(principal(true, false));

		Assertions.assertThrows(LockedException.class,
				() -> provider(List.of()).authenticate(new PatAuthenticationToken(RAW_TOKEN)));
	}

	/**
	 * A converter backed by an external user directory rejects inside {@code convert} instead of returning a principal —
	 * a disabled principal is not representable, since Spring's {@code User.enabled} is final. The provider must let that
	 * exception through unchanged rather than turn it into a generic bad-credentials answer.
	 */
	@Test
	void propagatesARejectionFromTheConverter() {
		Mockito.when(patConverter.convert(Mockito.any())).thenThrow(new DisabledException("User account is disabled"));

		Assertions.assertThrows(DisabledException.class,
				() -> provider(List.of()).authenticate(new PatAuthenticationToken(RAW_TOKEN)));
	}

	@Test
	void runsVerificationChecksWhenARequestIsBound() {
		bindRequest();

		provider(List.of(verificationCheck)).authenticate(new PatAuthenticationToken(RAW_TOKEN));

		Mockito.verify(verificationCheck).check(Mockito.eq(record), Mockito.any());
	}

	@Test
	void propagatesTheFailureOfAVerificationCheck() {
		bindRequest();
		Mockito.doThrow(new BadCredentialsException("wrong network"))
				.when(verificationCheck)
				.check(Mockito.any(), Mockito.any());

		Assertions.assertThrows(BadCredentialsException.class,
				() -> provider(List.of(verificationCheck)).authenticate(new PatAuthenticationToken(RAW_TOKEN)));
		Mockito.verify(tokenStore, Mockito.never()).update(Mockito.any());
	}

	/**
	 * Without a bound request the checks are skipped and authentication succeeds. That is deliberate — the provider is
	 * also reachable outside a servlet request — but it means a rule must never live in a {@code PatVerificationCheck}
	 * alone, which is what this test pins down.
	 */
	@Test
	void skipsVerificationChecksWithoutABoundRequest() {
		Authentication authentication =
				provider(List.of(verificationCheck)).authenticate(new PatAuthenticationToken(RAW_TOKEN));

		Assertions.assertTrue(authentication.isAuthenticated());
		Mockito.verify(verificationCheck, Mockito.never()).check(Mockito.any(), Mockito.any());
	}

	@Test
	void stampsLastUsedAtOnTheFirstUse() {
		provider(List.of()).authenticate(new PatAuthenticationToken(RAW_TOKEN));

		Assertions.assertNotNull(record.getLastUsedAt());
		Mockito.verify(tokenStore).update(record);
	}

	/**
	 * The throttle is the only thing between a token used on every request and one store write per request.
	 */
	@Test
	void writesLastUsedAtAtMostOncePerThrottleInterval() {
		PatAuthenticationProvider provider = provider(List.of());

		provider.authenticate(new PatAuthenticationToken(RAW_TOKEN));
		provider.authenticate(new PatAuthenticationToken(RAW_TOKEN));
		provider.authenticate(new PatAuthenticationToken(RAW_TOKEN));

		Mockito.verify(tokenStore, Mockito.times(1)).update(record);
	}

	@Test
	void writesLastUsedAtAgainAfterTheThrottleInterval() {
		record.setLastUsedAt(Instant.now().minus(THROTTLE).minus(Duration.ofSeconds(1)));

		provider(List.of()).authenticate(new PatAuthenticationToken(RAW_TOKEN));

		Mockito.verify(tokenStore).update(record);
	}

	@Test
	void supportsOnlyItsOwnAuthenticationToken() {
		PatAuthenticationProvider provider = provider(List.of());

		Assertions.assertTrue(provider.supports(PatAuthenticationToken.class));
		Assertions.assertFalse(provider.supports(PatAuthentication.class));
	}

	private PatAuthenticationProvider provider(List<PatVerificationCheck> checks) {
		return new PatAuthenticationProvider(tokenStore, patConverter, passwordEncoder, checks, THROTTLE, "uaapat");
	}

	private static void bindRequest() {
		RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
	}

	private static UserDetails enabledPrincipal() {
		return new User("admin", "", List.of(new SimpleGrantedAuthority("Manager")));
	}

	private static UserDetails principal(boolean enabled, boolean accountNonLocked) {
		return new User("admin", "", enabled, true, true, accountNonLocked, Collections.emptyList());
	}
}
