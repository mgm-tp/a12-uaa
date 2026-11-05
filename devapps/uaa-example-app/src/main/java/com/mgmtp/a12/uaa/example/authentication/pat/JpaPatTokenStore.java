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
package com.mgmtp.a12.uaa.example.authentication.pat;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import jakarta.inject.Inject;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;
import com.mgmtp.a12.uaa.example.entity.PatTokenEntity;
import com.mgmtp.a12.uaa.example.repository.PatTokenRepository;

/**
 * Database-backed {@code PatTokenStore} of the example application — the reference for what a project has to provide to
 * use personal access tokens. UAA ships an in-memory store for development only; token records must survive a restart,
 * so a real deployment always replaces it.
 * <p>
 * Being a {@code @Component}, this bean simply wins over the in-memory default, which is declared
 * {@code @ConditionalOnMissingBean}.
 */
@Component
@ConditionalOnAuthentication(AuthenticationType.PERSONAL_ACCESS_TOKEN)
public class JpaPatTokenStore implements PatTokenStore {

	@Inject
	private PatTokenRepository patTokenRepository;

	@Override
	@Transactional
	public void store(PatTokenRecord record) {
		patTokenRepository.save(toEntity(record));
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<PatTokenRecord> findById(String tokenId) {
		return patTokenRepository.findById(tokenId).map(JpaPatTokenStore::toRecord);
	}

	@Override
	@Transactional(readOnly = true)
	public List<PatTokenRecord> findByUsername(String username) {
		return patTokenRepository.findByUsername(username).stream()
			.map(JpaPatTokenStore::toRecord)
			.toList();
	}

	/**
	 * Persists the mutable fields only; the immutable columns are mapped {@code updatable = false}, so no caller can
	 * rewrite a token's hash or owner.
	 */
	@Override
	@Transactional
	public void update(PatTokenRecord record) {
		PatTokenEntity entity = patTokenRepository.findById(record.getTokenId())
			.orElseThrow(() -> new IllegalStateException(
					"No personal access token [%s] to update.".formatted(record.getTokenId())));
		entity.setName(record.getName());
		entity.setRevoked(record.isRevoked());
		entity.setRevokedAt(record.getRevokedAt());
		entity.setLastUsedAt(record.getLastUsedAt());
		patTokenRepository.save(entity);
	}

	/**
	 * Deletes the rows that died before the cutoff — expired by {@code expiresAt}, revoked by {@code revokedAt}. The
	 * cutoff arrives from the clean-up job, already reduced by
	 * {@code mgmtp.a12.uaa.authentication.pat.cleanup.retention}, which the {@code pat} profile enables.
	 */
	@Override
	@Transactional
	public int deleteExpired(Instant cutoff) {
		return patTokenRepository.deleteByRevokedTrueAndRevokedAtBeforeOrExpiresAtNotNullAndExpiresAtBefore(cutoff,
				cutoff);
	}

	private static PatTokenEntity toEntity(PatTokenRecord record) {
		PatTokenEntity entity = new PatTokenEntity();
		entity.setTokenId(record.getTokenId());
		entity.setSecretHash(record.getSecretHash());
		entity.setUsername(record.getUsername());
		entity.setName(record.getName());
		entity.setCreatedAt(record.getCreatedAt());
		entity.setExpiresAt(record.getExpiresAt());
		entity.setRevoked(record.isRevoked());
		entity.setRevokedAt(record.getRevokedAt());
		entity.setLastUsedAt(record.getLastUsedAt());
		return entity;
	}

	private static PatTokenRecord toRecord(PatTokenEntity entity) {
		PatTokenRecord record = new PatTokenRecord(entity.getTokenId(), entity.getSecretHash(), entity.getUsername(),
				entity.getName(), entity.getCreatedAt(), entity.getExpiresAt());
		record.setRevoked(entity.isRevoked());
		record.setRevokedAt(entity.getRevokedAt());
		record.setLastUsedAt(entity.getLastUsedAt());
		return record;
	}
}
