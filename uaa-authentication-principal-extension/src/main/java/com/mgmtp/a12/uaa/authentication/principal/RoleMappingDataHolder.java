// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal;

import java.io.Serializable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Holds {@link RoleDefinition} object for custom role mapping.
 */
public class RoleMappingDataHolder implements Serializable {

	private List<RoleDefinition> roles;
	private Map<String, RoleDefinition> rolesByName = new HashMap<>();

	public List<RoleDefinition> getRoles() {
		return roles;
	}
	
	public static RoleMappingDataHolder empty() {
		return new RoleMappingDataHolder();
	}

	public RoleMappingDataHolder setRoles(List<RoleDefinition> roles) {
		this.roles = roles;
		prepareData();
		return this;
	}

	public RoleDefinition getRoleByName(String roleName) {
		return rolesByName.get(roleName);
	}

	private void prepareData() {
		roles.stream()
			.forEach(role -> {
				rolesByName.put(role.getName(), role);
			});
	}

	@Override
	public String toString() {
		return "AccessRightDataHolder [rolesByName=" + rolesByName + "]";
	}

}
