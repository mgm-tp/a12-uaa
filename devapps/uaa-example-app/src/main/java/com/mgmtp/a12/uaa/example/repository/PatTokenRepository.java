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
