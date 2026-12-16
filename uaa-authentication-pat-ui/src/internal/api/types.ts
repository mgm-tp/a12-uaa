// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

/**
 * Metadata of one personal access token, as returned by `GET …/pat`. Never carries the secret — the token string is
 * available only in the response of the creating request.
 */
export interface PatTokenView {
	/** Identifier of the token, used as the path variable when revoking it. */
	readonly tokenId: string;
	/** Label the user chose to recognize the token. */
	readonly name: string;
	/** ISO-8601 instant the token was created. */
	readonly createdAt: string;
	/** ISO-8601 instant the token expires, or `null` for a non-expiring token. */
	readonly expiresAt: string | null;
	/**
	 * Whether the token was revoked. Revocation is permanent, and always `false` in the list response — that endpoint
	 * leaves revoked tokens out.
	 */
	readonly revoked: boolean;
	/** ISO-8601 instant of the revocation, `null` while the token is not revoked. */
	readonly revokedAt: string | null;
	/** ISO-8601 instant of the last successful authentication with this token, `null` if never used. */
	readonly lastUsedAt: string | null;
	/** Server side verdict: neither revoked nor expired. */
	readonly active: boolean;
}

/**
 * Body of `POST …/pat`. The lifetime is a number of days; the server computes the absolute expiry.
 */
export interface CreatePatRequest {
	/** Label for the new token. */
	readonly name: string;
	/**
	 * Requested lifetime in days. Omit for a non-expiring token, which the server only grants when
	 * `mgmtp.a12.uaa.authentication.pat.allow-non-expiring` is enabled; otherwise it applies the configured default
	 * lifetime.
	 */
	readonly expiresInDays?: number;
}

/**
 * Response of `POST …/pat` — the only time the token string is available.
 */
export interface CreatedPat {
	/** Identifier of the created token. */
	readonly tokenId: string;
	/** The full token string, to be sent as `Authorization: PAT <token>`. Never retrievable again. */
	readonly token: string;
	/** Label of the created token. */
	readonly name: string;
	/** ISO-8601 instant the token was created. */
	readonly createdAt: string;
	/** ISO-8601 instant the token expires, or `null` for a non-expiring token. */
	readonly expiresAt: string | null;
}
