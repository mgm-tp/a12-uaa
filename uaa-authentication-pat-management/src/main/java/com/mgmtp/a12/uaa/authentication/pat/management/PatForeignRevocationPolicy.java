// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.management;

import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;

/**
 * Decides whether a user may revoke a token they do not own. Only consulted for foreign tokens - an owner can always
 * revoke their own.
 * <p>
 * Without a bean of this type cross-user revocation is denied. Declare one to grant it, for example to a helpdesk role.
 */
public interface PatForeignRevocationPolicy {

	/**
	 * Decides about one foreign token.
	 *
	 * @param username the revoking user
	 * @param token the foreign token
	 * @return {@code true} to let the revocation through, {@code false} to answer as if the token did not exist
	 */
	boolean canRevoke(String username, PatTokenRecord token);
}
