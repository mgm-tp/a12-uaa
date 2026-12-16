// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.user;

import java.util.Collection;
import java.util.Collections;

import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;

/**
 * Manager responsible for finding local users and creating principal for authorization. 
 *
 */
public interface LocalUserManager {

	/**
	 * Find local user by username.
	 * @param userName as username
	 * @return LocalUser object
	 */
	LocalUser findLocalUser(String userName);

	/**
	 * Create a principal for authorization. Most implementation will convert local user into a {@link AbstractExtendedPrincipal} type.
	 * 
	 * @param userName as username
	 * @return AbstractExtendedUser object
	 */
	AbstractExtendedPrincipal<?> createPrincipal(String userName);

	/**
	 * Reload local user data
	 * @param data in Json/Yaml format
	 */
	default Collection<? extends LocalUser> reloadUsers(String data) {
		return Collections.emptyList();
	}

}