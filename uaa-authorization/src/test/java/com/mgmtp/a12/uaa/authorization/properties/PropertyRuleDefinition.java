// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.properties;

import java.util.List;

public class PropertyRuleDefinition {
	private String path;

	public String getPath() {
		return path;
	}

	public List<String> getRights() {
		return rights;
	}

	public void setRights(List<String> rights) {
		this.rights = rights;
	}

	public void setPath(String path) {
		this.path = path;
	}

	private List<String> rights;
}
