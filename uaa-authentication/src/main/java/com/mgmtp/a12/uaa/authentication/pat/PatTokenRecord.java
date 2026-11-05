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
