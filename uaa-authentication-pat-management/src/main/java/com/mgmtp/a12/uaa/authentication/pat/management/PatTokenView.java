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
package com.mgmtp.a12.uaa.authentication.pat.management;

import java.time.Instant;

import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;

/**
 * Metadata-only projection of a {@link PatTokenRecord} for list and get responses. Carries neither the secret hash nor
 * the token string.
 *
 * @param tokenId identifier of the token record
 * @param name label of the token
 * @param createdAt creation timestamp
 * @param expiresAt expiry timestamp, {@code null} for a non-expiring token
 * @param revoked whether the token was revoked
 * @param revokedAt revocation timestamp, {@code null} when not revoked
 * @param lastUsedAt timestamp of the last successful authentication, {@code null} when never used
 * @param active whether the token is neither revoked nor expired
 */
public record PatTokenView(String tokenId, String name, Instant createdAt, Instant expiresAt, boolean revoked,
		Instant revokedAt, Instant lastUsedAt, boolean active) {

	/**
	 * Projects a record onto the view.
	 *
	 * @param record the stored record
	 * @return the metadata-only view
	 */
	public static PatTokenView from(PatTokenRecord record) {
		return new PatTokenView(record.getTokenId(), record.getName(), record.getCreatedAt(), record.getExpiresAt(),
				record.isRevoked(), record.getRevokedAt(), record.getLastUsedAt(), record.isActive());
	}
}
