// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.management;

import java.util.List;

/**
 * Token lifecycle operations — creating, listing, revoking and renaming. Every operation is scoped to a username: a
 * caller only reaches tokens they own, unless a {@link PatForeignRevocationPolicy} says otherwise.
 * <p>
 * Declaring a bean of this type replaces the shipped implementation.
 */
public interface PatManagementService {

	/**
	 * Runs the creation policies, generates a token and stores its hash.
	 *
	 * @param username owner of the new token
	 * @param request the creation request
	 * @return the created token — the only time the token string is available
	 * @throws PatCreationPolicyException when a policy rejects the request
	 */
	CreatedPat create(String username, PatCreationRequest request);

	/**
	 * Lists the tokens a user can still act on. Expired tokens are included — a user typically wants to replace them —
	 * revoked ones are not, since revocation is permanent.
	 *
	 * @param username owner whose tokens are listed
	 * @return metadata of the tokens of that user, expired ones included, revoked ones excluded
	 */
	List<PatTokenView> list(String username);

	/**
	 * Marks the token revoked. Revocation is permanent — a revoked token is never reactivated.
	 * <p>
	 * Revoking a token of another user requires a {@link PatForeignRevocationPolicy} that allows it.
	 *
	 * @param tokenId identifier of the token
	 * @param username the revoking user
	 * @throws PatNotFoundException when unknown, or owned by someone else and not revocable by this user
	 */
	void revoke(String tokenId, String username);

	/**
	 * Renames the token.
	 *
	 * @param tokenId identifier of the token
	 * @param username expected owner
	 * @param newName the new label
	 * @throws PatNotFoundException when unknown or owned by someone else
	 */
	void rename(String tokenId, String username, String newName);
}
