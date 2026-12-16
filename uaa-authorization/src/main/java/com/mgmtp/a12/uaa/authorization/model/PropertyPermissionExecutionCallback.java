// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

import java.util.Set;

public interface PropertyPermissionExecutionCallback {

	/**
	 * This function is triggered after a property permission is executed.
	 * Useful to debug property permission execution.
	 * <p>
	 * For example: You want to know the which properties are not allowed to write and make the property permission "entity_for_admin" failed,
	 * then let put the breakpoint at this function (in implementation class) and set the condition of breakpoint like: name.equal("entity_for_admin").
	 * When the property permission "entity_for_admin" is executed, breakpoint will be triggered
	 */
	void rightExecuted(String name, boolean result, Set<String> updatedProperties, Set<String> invalidProperties);

}