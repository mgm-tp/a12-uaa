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
package com.mgmtp.a12.uaa.authentication.pat.management.internal;

import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;
import com.mgmtp.a12.uaa.authentication.pat.management.CreatedPat;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationPolicy;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationPolicyException;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationRequest;
import com.mgmtp.a12.uaa.authentication.pat.management.PatForeignRevocationPolicy;
import com.mgmtp.a12.uaa.authentication.pat.management.PatNotFoundException;
import com.mgmtp.a12.uaa.authentication.pat.management.PatTokenView;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PatManagementServiceImplTest {

	private static final String OWNER = "admin";

	@Mock
	private PatTokenStore tokenStore;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private PatSecretGenerator secretGenerator;

	@Mock
	private PatCreationPolicy creationPolicy;

	private AuthenticationProperties properties;

	@BeforeEach
	void setUp() {
		properties = new AuthenticationProperties();
		Mockito.when(secretGenerator.generateTokenId()).thenReturn("theTokenId");
		Mockito.when(secretGenerator.generateSecret()).thenReturn("theSecret");
		Mockito.when(passwordEncoder.encode("theSecret")).thenReturn("$2a$10$hash");
	}

	@Test
	void createStoresTheHashAndReturnsTheTokenStringOnce() {
		CreatedPat created = service().create(OWNER, new PatCreationRequest("my MCP client", 30));

		ArgumentCaptor<PatTokenRecord> stored = ArgumentCaptor.forClass(PatTokenRecord.class);
		Mockito.verify(tokenStore).store(stored.capture());
		Assertions.assertEquals("$2a$10$hash", stored.getValue().getSecretHash());
		Assertions.assertEquals(OWNER, stored.getValue().getUsername());
		Assertions.assertEquals("my MCP client", stored.getValue().getName());
		Assertions.assertEquals("uaapat_theTokenId_theSecret", created.token());
		Assertions.assertEquals("theTokenId", created.tokenId());
	}

	@Test
	void createUsesTheConfiguredTokenPrefix() {
		properties.getPat().setTokenPrefix("acme");

		CreatedPat created = service().create(OWNER, new PatCreationRequest("my MCP client", 30));

		Assertions.assertEquals("acme_theTokenId_theSecret", created.token());
	}

	/**
	 * The expiry is computed from the server clock, so a client with a wrong clock cannot stretch a lifetime.
	 */
	@Test
	void createComputesTheExpiryServerSide() {
		Instant before = Instant.now();

		service().create(OWNER, new PatCreationRequest("ci runner", 30));

		ArgumentCaptor<PatTokenRecord> stored = ArgumentCaptor.forClass(PatTokenRecord.class);
		Mockito.verify(tokenStore).store(stored.capture());
		Instant expiresAt = stored.getValue().getExpiresAt();
		Assertions.assertFalse(expiresAt.isBefore(before.plus(Duration.ofDays(30))));
		Assertions.assertFalse(expiresAt.isAfter(Instant.now().plus(Duration.ofDays(30))));
	}

	@Test
	void createAppliesTheDefaultLifetimeWhenNonExpiringIsForbidden() {
		properties.getPat().setAllowNonExpiring(false);
		properties.getPat().setDefaultLifetime(Duration.ofDays(7));

		service().create(OWNER, new PatCreationRequest("no lifetime given", null));

		ArgumentCaptor<PatTokenRecord> stored = ArgumentCaptor.forClass(PatTokenRecord.class);
		Mockito.verify(tokenStore).store(stored.capture());
		Assertions.assertEquals(7,
				ChronoUnit.DAYS.between(stored.getValue().getCreatedAt(), stored.getValue().getExpiresAt()));
	}

	/**
	 * A sub-day default would otherwise round down to zero days and produce a token that is expired on arrival.
	 */
	@Test
	void createRoundsASubDayDefaultLifetimeUpToOneDay() {
		properties.getPat().setAllowNonExpiring(false);
		properties.getPat().setDefaultLifetime(Duration.ofHours(2));

		service().create(OWNER, new PatCreationRequest("no lifetime given", null));

		ArgumentCaptor<PatTokenRecord> stored = ArgumentCaptor.forClass(PatTokenRecord.class);
		Mockito.verify(tokenStore).store(stored.capture());
		Assertions.assertEquals(1,
				ChronoUnit.DAYS.between(stored.getValue().getCreatedAt(), stored.getValue().getExpiresAt()));
	}

	@Test
	void createKeepsATokenNonExpiringWhenTheConfigurationPermitsIt() {
		properties.getPat().setAllowNonExpiring(true);

		service().create(OWNER, new PatCreationRequest("forever", null));

		ArgumentCaptor<PatTokenRecord> stored = ArgumentCaptor.forClass(PatTokenRecord.class);
		Mockito.verify(tokenStore).store(stored.capture());
		Assertions.assertNull(stored.getValue().getExpiresAt());
	}

	@Test
	void createRunsThePoliciesAndStoresNothingOnRejection() {
		Mockito.doThrow(new PatCreationPolicyException("too many tokens"))
				.when(creationPolicy)
				.evaluate(Mockito.eq(OWNER), Mockito.any());

		Assertions.assertThrows(PatCreationPolicyException.class,
				() -> service().create(OWNER, new PatCreationRequest("rejected", 30)));
		Mockito.verify(tokenStore, Mockito.never()).store(Mockito.any());
	}

	/**
	 * The policies see the lifetime the server settled on, not the {@code null} the request came with — otherwise every
	 * policy would have to resolve the default itself.
	 */
	@Test
	void createLetsThePoliciesSeeTheEffectiveLifetime() {
		properties.getPat().setAllowNonExpiring(false);
		properties.getPat().setDefaultLifetime(Duration.ofDays(30));

		service().create(OWNER, new PatCreationRequest("no lifetime given", null));

		ArgumentCaptor<PatCreationRequest> evaluated = ArgumentCaptor.forClass(PatCreationRequest.class);
		Mockito.verify(creationPolicy).evaluate(Mockito.eq(OWNER), evaluated.capture());
		Assertions.assertEquals(30, evaluated.getValue().getExpiresInDays());
	}

	/**
	 * A revoked token vanishes from the list at once, while its record lives on for the audit trail. An
	 * <strong>expired</strong> token stays listed: that listing is where the owner reads why their client stopped
	 * working, and it is what the clean-up retention keeps alive for a while.
	 */
	@Test
	void listHidesRevokedTokensButKeepsExpiredOnes() {
		PatTokenRecord active = record("active", OWNER, Instant.now().plus(Duration.ofDays(10)));
		PatTokenRecord expired = record("expired", OWNER, Instant.now().minus(Duration.ofDays(1)));
		PatTokenRecord revoked = record("revoked", OWNER, Instant.now().plus(Duration.ofDays(10)));
		revoked.setRevoked(true);
		revoked.setRevokedAt(Instant.now());
		Mockito.when(tokenStore.findByUsername(OWNER)).thenReturn(List.of(active, expired, revoked));

		List<PatTokenView> views = service().list(OWNER);

		Assertions.assertEquals(List.of("active", "expired"), views.stream().map(PatTokenView::tokenId).toList());
		Assertions.assertTrue(views.get(0).active());
		Assertions.assertFalse(views.get(1).active(), "the expired token is listed, but not as active");
	}

	@Test
	void revokeMarksTheRecordAndStampsTheMoment() {
		PatTokenRecord record = record("theTokenId", OWNER, Instant.now().plus(Duration.ofDays(10)));
		Mockito.when(tokenStore.findById("theTokenId")).thenReturn(Optional.of(record));

		service().revoke("theTokenId", OWNER);

		Assertions.assertTrue(record.isRevoked());
		Assertions.assertNotNull(record.getRevokedAt());
		Mockito.verify(tokenStore).update(record);
	}

	/**
	 * Revoking twice keeps the first revocation timestamp — that timestamp is audit data, and the second call writes
	 * nothing at all.
	 */
	@Test
	void revokeIsIdempotent() {
		Instant revokedAt = Instant.now().minus(Duration.ofDays(2));
		PatTokenRecord record = record("theTokenId", OWNER, Instant.now().plus(Duration.ofDays(10)));
		record.setRevoked(true);
		record.setRevokedAt(revokedAt);
		Mockito.when(tokenStore.findById("theTokenId")).thenReturn(Optional.of(record));

		service().revoke("theTokenId", OWNER);

		Assertions.assertEquals(revokedAt, record.getRevokedAt());
		Mockito.verify(tokenStore, Mockito.never()).update(Mockito.any());
	}

	@Test
	void revokeAnswersNotFoundForAnUnknownToken() {
		Mockito.when(tokenStore.findById("unknown")).thenReturn(Optional.empty());

		Assertions.assertThrows(PatNotFoundException.class, () -> service().revoke("unknown", OWNER));
	}

	/**
	 * A foreign token answers exactly as an unknown one does, so the endpoint cannot be used to find out which token ids
	 * other users hold.
	 */
	@Test
	void revokeAnswersNotFoundForAForeignToken() {
		PatTokenRecord foreign = record("foreign", "reviewer", Instant.now().plus(Duration.ofDays(10)));
		Mockito.when(tokenStore.findById("foreign")).thenReturn(Optional.of(foreign));

		PatNotFoundException unknown =
				Assertions.assertThrows(PatNotFoundException.class, () -> service().revoke("nobodysToken", OWNER));
		PatNotFoundException notOurs =
				Assertions.assertThrows(PatNotFoundException.class, () -> service().revoke("foreign", OWNER));

		Assertions.assertEquals(unknown.getMessage().replace("nobodysToken", "X"),
				notOurs.getMessage().replace("foreign", "X"));
		Assertions.assertFalse(foreign.isRevoked());
	}

	/**
	 * A {@link PatForeignRevocationPolicy} is the seam a project declares to hand cross-user revocation to a helpdesk
	 * role. Without such a bean revocation is denied, which the test above pins; this one proves the seam works.
	 */
	@Test
	void revokeAcceptsAForeignTokenWhenThePolicyAllowsIt() {
		PatTokenRecord foreign = record("foreign", "reviewer", Instant.now().plus(Duration.ofDays(10)));
		Mockito.when(tokenStore.findById("foreign")).thenReturn(Optional.of(foreign));

		service((username, token) -> "helpdesk".equals(username)).revoke("foreign", "helpdesk");

		Assertions.assertTrue(foreign.isRevoked());
		Mockito.verify(tokenStore).update(foreign);
	}

	/** The policy only decides about foreign tokens — an owner never needs one. */
	@Test
	void revokeIgnoresThePolicyForAnOwnToken() {
		PatTokenRecord own = record("theTokenId", OWNER, Instant.now().plus(Duration.ofDays(10)));
		Mockito.when(tokenStore.findById("theTokenId")).thenReturn(Optional.of(own));
		PatForeignRevocationPolicy denyAll = Mockito.mock(PatForeignRevocationPolicy.class);

		service(denyAll).revoke("theTokenId", OWNER);

		Assertions.assertTrue(own.isRevoked());
		Mockito.verifyNoInteractions(denyAll);
	}

	@Test
	void renameWritesTheNewLabel() {
		PatTokenRecord record = record("theTokenId", OWNER, Instant.now().plus(Duration.ofDays(10)));
		Mockito.when(tokenStore.findById("theTokenId")).thenReturn(Optional.of(record));

		service().rename("theTokenId", OWNER, "renamed");

		Assertions.assertEquals("renamed", record.getName());
		Mockito.verify(tokenStore).update(record);
	}

	@Test
	void renameAnswersNotFoundForAForeignToken() {
		PatTokenRecord foreign = record("foreign", "reviewer", Instant.now().plus(Duration.ofDays(10)));
		Mockito.when(tokenStore.findById("foreign")).thenReturn(Optional.of(foreign));

		Assertions.assertThrows(PatNotFoundException.class, () -> service().rename("foreign", OWNER, "mine now"));
		Assertions.assertEquals("token foreign", foreign.getName());
		Mockito.verify(tokenStore, Mockito.never()).update(Mockito.any());
	}

	private PatManagementServiceImpl service() {
		return new PatManagementServiceImpl(tokenStore, passwordEncoder, secretGenerator, List.of(creationPolicy),
				properties, Optional.empty());
	}

	private PatManagementServiceImpl service(PatForeignRevocationPolicy foreignRevocationPolicy) {
		return new PatManagementServiceImpl(tokenStore, passwordEncoder, secretGenerator, List.of(creationPolicy),
				properties, Optional.of(foreignRevocationPolicy));
	}

	private static PatTokenRecord record(String tokenId, String username, Instant expiresAt) {
		return new PatTokenRecord(tokenId, "$2a$10$hash", username, "token " + tokenId,
				Instant.now().minus(Duration.ofDays(1)), expiresAt);
	}
}
