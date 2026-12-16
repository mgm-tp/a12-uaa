// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat;

import java.io.Serializable;
import java.time.Instant;

/**
 * Stored representation of a personal access token: everything but the secret, which is kept as a BCrypt hash only.
 * <p>
 * {@link Serializable}, so the record can also be held in a cache that stores by value.
 */
public class PatTokenRecord implements Serializable {

	private final String tokenId;
	private final String secretHash;
	private final String username;
	private String name;
	private final Instant createdAt;
	private Instant expiresAt;
	private boolean revoked;
	private Instant revokedAt;
	private Instant lastUsedAt;

	public PatTokenRecord(String tokenId, String secretHash, String username, String name, Instant createdAt,
			Instant expiresAt) {
		this.tokenId = tokenId;
		this.secretHash = secretHash;
		this.username = username;
		this.name = name;
		this.createdAt = createdAt;
		this.expiresAt = expiresAt;
	}

	public String getTokenId() {
		return tokenId;
	}

	public String getSecretHash() {
		return secretHash;
	}

	public String getUsername() {
		return username;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(Instant expiresAt) {
		this.expiresAt = expiresAt;
	}

	public boolean isRevoked() {
		return revoked;
	}

	public void setRevoked(boolean revoked) {
		this.revoked = revoked;
	}

	public Instant getRevokedAt() {
		return revokedAt;
	}

	public void setRevokedAt(Instant revokedAt) {
		this.revokedAt = revokedAt;
	}

	public Instant getLastUsedAt() {
		return lastUsedAt;
	}

	public void setLastUsedAt(Instant lastUsedAt) {
		this.lastUsedAt = lastUsedAt;
	}

	public boolean isExpired() {
		return expiresAt != null && Instant.now().isAfter(expiresAt);
	}

	public boolean isActive() {
		return !revoked && !isExpired();
	}
}
