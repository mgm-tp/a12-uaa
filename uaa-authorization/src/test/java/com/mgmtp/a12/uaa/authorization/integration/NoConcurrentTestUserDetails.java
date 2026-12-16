// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.integration;

public class NoConcurrentTestUserDetails extends TestUserDetails {

	private int permissioncheckLevel = 0;

	public boolean runPrivileged() {
		return permissioncheckLevel >= 1;
	}

	public void permissionCheckStarted() {
		permissioncheckLevel++;
	}

	public void permissionCheckFinished() {
		permissioncheckLevel--;
	}

	public int getPermissioncheckLevel() {
		return permissioncheckLevel;
	}

	public NoConcurrentTestUserDetails(String userName) {
		super(userName);
	}

}
