// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal;

import java.io.Serializable;
import java.util.LinkedList;
import java.util.List;

/**
 * Mapping between Role -> Access Right.
 */
public class RoleDefinition implements Serializable {

	private String name;
	private String description;
	private List<String> accessRights = new LinkedList<>();

	public RoleDefinition() {
		super();
	}

	public RoleDefinition(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public List<String> getAccessRights() {
		return accessRights;
	}

	public void setAccessRights(List<String> accessRights) {
		this.accessRights = accessRights;
	}

	public void addAccessRight(String accessRight) {
		accessRights.add(accessRight);
	}

	@Override
	public String toString() {
		return "RoleDefinition [name=" + name + ", description=" + description + ", accessRights=" + accessRights + "]";
	}

}
