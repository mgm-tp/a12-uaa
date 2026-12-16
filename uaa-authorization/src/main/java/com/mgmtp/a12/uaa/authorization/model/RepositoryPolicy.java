// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

import java.util.LinkedHashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import tools.jackson.databind.annotation.JsonDeserialize;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
	"templates"
})
public class RepositoryPolicy extends AbstractPolicy {

	@JsonDeserialize(as = LinkedHashSet.class)
	@JsonProperty("templates")
	private Set<String> templates = new LinkedHashSet<>();

	public Set<String> getTemplates() {
		return templates;
	}

	void setTemplates(Set<String> templates) {
		this.templates = templates;
	}

	@Override
	public String toString() {
		return super.toString() + " RepositoryPolicy [templates=" + templates + "]";
	}
}
