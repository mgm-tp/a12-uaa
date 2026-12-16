// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal;

/**
 * Load Role - Access right mapping from a source.
 *
 */
public interface RoleMappingLoader<T> {

	/**
	 * Load mapping from a source. It might be a static resource or transient data
	 *
	 * @param payload a source token
	 * @return RoleMappingDataHolder
	 */
	RoleMappingDataHolder loadData(T payload);

	/**
	 * Update previously loaded data.
	 *
	 * @param data updated data.
	 * @return RoleMappingDataHolder
	 * @throws UnableToUpdateMappingException not support
	 */
	RoleMappingDataHolder updateData(String data) throws UnableToUpdateMappingException;

}
