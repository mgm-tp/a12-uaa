// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal;

import java.util.LinkedList;
import java.util.List;

/**
 * Standard object for access right definition stored in the token.  
 *
 */
public class AccessRightDefinition {

	private String roleName;
	private List<String> accessRightsNames = new LinkedList<>();

	public AccessRightDefinition(String roleName) {
		this.roleName = roleName;
	}

	public String getRoleName() {
		return roleName;
	}

	public void addAccessRightName(String accessRightName) {
		accessRightsNames.add(accessRightName);
	}

	public List<String> getAccessRightsNames() {
		return accessRightsNames;
	}

}
