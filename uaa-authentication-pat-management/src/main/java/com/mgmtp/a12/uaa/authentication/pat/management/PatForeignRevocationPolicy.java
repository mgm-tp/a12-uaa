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
