// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.user;

import java.util.Collection;
import java.util.Collections;

import org.springframework.core.io.Resource;

/**
 * Loads user from a given data source.  
 *
 * @param <T> user object type.
 */
public interface LocalUserLoader<T extends LocalUser> {

	default T loadUser(Resource resource) {
		return null;
	}

	default Collection<T> loadUsers(Resource resource) {
		return Collections.emptyList();
	}
}