// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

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
