// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

public interface PermissionExecutionCallback {

	/**
	 * This function is triggered after a permission is executed.
	 * Useful to debug permission execution.
	 * <p>
	 * For example: You want to know the result of the permission name "admin_permission",
	 * then let put the breakpoint at this function (in implementation class) and set the condition of breakpoint like: name.equal("admin_permission").
	 * When the permission "admin_permission" is executed, breakpoint will be triggered
	 */
	void permissionExecuted(String name, Object result);

}