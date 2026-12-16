// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.management;

import java.time.Instant;

/**
 * Result of a token creation. The token string is returned exactly once — only its BCrypt hash is persisted, so it
 * cannot be recovered afterwards.
 *
 * @param tokenId identifier of the created record
 * @param token the full token string {@code <prefix>_<tokenId>_<secret>}
 * @param name label of the token
 * @param createdAt creation timestamp
 * @param expiresAt expiry timestamp, {@code null} for a non-expiring token
 */
public record CreatedPat(String tokenId, String token, String name, Instant createdAt, Instant expiresAt) {
}
