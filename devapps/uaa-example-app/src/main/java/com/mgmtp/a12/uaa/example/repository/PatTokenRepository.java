// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.repository;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mgmtp.a12.uaa.example.entity.PatTokenEntity;

public interface PatTokenRepository extends JpaRepository<PatTokenEntity, String> {

	List<PatTokenEntity> findByUsername(String username);

	/**
	 * Deletes the tokens that died before the cutoff — revoked ones by their {@code revokedAt}, expired ones by their
	 * {@code expiresAt}. A token without an expiry stays unless it was revoked.
	 * <p>
	 * Derived-name precedence works out as
	 * {@code (revoked = true AND revokedAt < cutoff) OR (expiresAt IS NOT NULL AND expiresAt < cutoff)} — {@code Or} splits
	 * the criteria into parts, {@code And} binds inside a part. Hence the same instant is passed twice.
	 *
	 * @param revokedCutoff tokens revoked before this instant are removed
	 * @param expiredCutoff tokens expired before this instant are removed
	 * @return number of deleted rows
	 */
	int deleteByRevokedTrueAndRevokedAtBeforeOrExpiresAtNotNullAndExpiresAtBefore(Instant revokedCutoff,
			Instant expiredCutoff);
}
