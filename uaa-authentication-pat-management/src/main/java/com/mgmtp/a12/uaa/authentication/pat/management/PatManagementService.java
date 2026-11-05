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
