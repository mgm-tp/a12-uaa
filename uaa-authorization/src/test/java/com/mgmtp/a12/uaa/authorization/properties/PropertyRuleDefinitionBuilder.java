// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.properties;

import java.util.List;

public final class PropertyRuleDefinitionBuilder {
	private String path;
	private List<String> rights;

	private PropertyRuleDefinitionBuilder() {
	}

	public static PropertyRuleDefinitionBuilder aPropertyRuleDefinition() {
		return new PropertyRuleDefinitionBuilder();
	}

	public PropertyRuleDefinitionBuilder withPath(String path) {
		this.path = path;
		return this;
	}

	public PropertyRuleDefinitionBuilder withRights(List<String> rights) {
		this.rights = rights;
		return this;
	}

	public PropertyRuleDefinition build() {
		PropertyRuleDefinition propertyRuleDefinition = new PropertyRuleDefinition();
		propertyRuleDefinition.setPath(path);
		propertyRuleDefinition.setRights(rights);
		return propertyRuleDefinition;
	}
}
