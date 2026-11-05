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
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;
import com.mgmtp.a12.uaa.authentication.pat.internal.PatTokenFormat;
import com.mgmtp.a12.uaa.authentication.pat.management.CreatedPat;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationPolicy;
import com.mgmtp.a12.uaa.authentication.pat.management.PatCreationRequest;
import com.mgmtp.a12.uaa.authentication.pat.management.PatForeignRevocationPolicy;
import com.mgmtp.a12.uaa.authentication.pat.management.PatManagementService;
import com.mgmtp.a12.uaa.authentication.pat.management.PatNotFoundException;
import com.mgmtp.a12.uaa.authentication.pat.management.PatTokenView;

public class PatManagementServiceImpl implements PatManagementService {

	private static final Logger LOGGER = LoggerFactory.getLogger(PatManagementServiceImpl.class);

	private final PatTokenStore tokenStore;

	private final PasswordEncoder passwordEncoder;

	private final PatSecretGenerator secretGenerator;

	private final List<PatCreationPolicy> creationPolicies;

	private final AuthenticationProperties authenticationProperties;

	private final Optional<PatForeignRevocationPolicy> foreignRevocationPolicy;

	public PatManagementServiceImpl(PatTokenStore tokenStore, PasswordEncoder passwordEncoder,
			PatSecretGenerator secretGenerator, List<PatCreationPolicy> creationPolicies,
			AuthenticationProperties authenticationProperties,
			Optional<PatForeignRevocationPolicy> foreignRevocationPolicy) {
		this.tokenStore = tokenStore;
		this.passwordEncoder = passwordEncoder;
		this.secretGenerator = secretGenerator;
		this.creationPolicies = creationPolicies;
		this.authenticationProperties = authenticationProperties;
		this.foreignRevocationPolicy = foreignRevocationPolicy;
	}

	@Override
	public CreatedPat create(String username, PatCreationRequest request) {
		PatCreationRequest effectiveRequest = applyDefaultLifetime(request);
		creationPolicies.forEach(policy -> policy.evaluate(username, effectiveRequest));

		String tokenId = secretGenerator.generateTokenId();
		String secret = secretGenerator.generateSecret();
		Instant createdAt = Instant.now();
		PatTokenRecord record = new PatTokenRecord(tokenId, passwordEncoder.encode(secret), username,
				effectiveRequest.getName(), createdAt, expiryOf(effectiveRequest, createdAt));
		tokenStore.store(record);
		LOGGER.info("Created personal access token [{}] for user [{}], expires at [{}]", tokenId, username,
				record.getExpiresAt());

		String token = PatTokenFormat.format(authenticationProperties.getPat().getTokenPrefix(), tokenId, secret);
		return new CreatedPat(tokenId, token, record.getName(), record.getCreatedAt(), record.getExpiresAt());
	}

	@Override
	public List<PatTokenView> list(String username) {
		return tokenStore.findByUsername(username).stream()
			.filter(record -> !record.isRevoked())
			.map(PatTokenView::from)
			.toList();
	}

	@Override
	public void revoke(String tokenId, String username) {
		PatTokenRecord record = requireRevocableRecord(tokenId, username);
		if (record.isRevoked()) {
			LOGGER.debug("Personal access token [{}] is already revoked", tokenId);
			return;
		}
		record.setRevoked(true);
		record.setRevokedAt(Instant.now());
		tokenStore.update(record);
		LOGGER.info("User [{}] revoked personal access token [{}] of user [{}]", username, tokenId,
				record.getUsername());
	}

	@Override
	public void rename(String tokenId, String username, String newName) {
		PatTokenRecord record = requireOwnedRecord(tokenId, username);
		record.setName(newName);
		tokenStore.update(record);
	}

	private PatCreationRequest applyDefaultLifetime(PatCreationRequest request) {
		if (!request.isNonExpiring() || authenticationProperties.getPat().isAllowNonExpiring()) {
			return request;
		}
		int defaultDays = (int) Math.max(1, authenticationProperties.getPat().getDefaultLifetime().toDays());
		LOGGER.debug("No lifetime requested and non-expiring tokens are disabled, defaulting to [{}] days",
				defaultDays);
		return new PatCreationRequest(request.getName(), defaultDays);
	}

	private Instant expiryOf(PatCreationRequest request, Instant createdAt) {
		return request.isNonExpiring() ? null : createdAt.plus(Duration.ofDays(request.getExpiresInDays()));
	}

	private PatTokenRecord requireRevocableRecord(String tokenId, String username) {
		PatTokenRecord record = tokenStore.findById(tokenId).orElseThrow(() -> notFound(tokenId));
		if (record.getUsername().equals(username)) {
			return record;
		}
		if (!foreignRevocationPolicy.map(policy -> policy.canRevoke(username, record)).orElse(false)) {
			LOGGER.debug("User [{}] cannot revoke personal access token [{}]", username, tokenId);
			throw notFound(tokenId);
		}
		LOGGER.info("User [{}] revokes the foreign personal access token [{}]", username, tokenId);
		return record;
	}

	private PatTokenRecord requireOwnedRecord(String tokenId, String username) {
		return tokenStore.findById(tokenId)
			.filter(record -> record.getUsername().equals(username))
			.orElseThrow(() -> notFound(tokenId));
	}

	private PatNotFoundException notFound(String tokenId) {
		return new PatNotFoundException("No personal access token [%s] for the current user.".formatted(tokenId));
	}
}
