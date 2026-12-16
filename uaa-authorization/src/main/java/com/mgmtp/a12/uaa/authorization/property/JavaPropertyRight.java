// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.property;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * Enable to define property right in JAVA code.
 * <p>
 * On object read the code should manipulate properties based on user rights and implement custom logic.
 * On object change it's possible to detect changes which violates the permissions. 
 *
 */
public interface JavaPropertyRight<T, V extends UserDetails> {

	/**
	 * Check properties with custom logic. It's also possible to mask the properties with custom logic.
	 * <p>
	 * NOTE: return object must be the same instance as #resource parameter! It's returned to make it clear that the object is changed.
	 * 
	 * @return modified object
	 */
	T maskData(T resource, V principal);

	/**
	 * Compare persisted object with changed objects and return <code>true</code> when permissions are fulfilled.
	 */
	boolean checkPropertyChanges(T persistedResource, T updatedResource, V principal);

	@SuppressWarnings("unchecked")
	default boolean checkPropertyChangesObjects(Object persistedResource, Object updatedResource, UserDetails principal) {
		return checkPropertyChanges((T) persistedResource, (T) updatedResource, (V) principal);
	}

	@SuppressWarnings("unchecked")
	default T maskDataObject(Object resource, UserDetails principal) {
		return maskData((T) resource, (V) principal);
	}

}
