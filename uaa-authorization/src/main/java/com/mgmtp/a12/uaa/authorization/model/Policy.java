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
	"type",
	"rules"
})
public class Policy extends AbstractPolicy {

	@JsonDeserialize(as = LinkedHashSet.class)
	@JsonProperty("rules")
	private Set<String> rules = new LinkedHashSet<>();

	@JsonProperty("type")
	private PolicyType type = PolicyType.SpEL;

	public Set<String> getRules() {
		return rules;
	}

	void setRules(Set<String> rules) {
		this.rules = rules;
	}

	public PolicyType getType() {
		return type;
	}

	void setType(PolicyType type) {
		this.type = type;
	}

	@Override
	public String toString() {
		return "Policy [rules=" + rules + ", type=" + type + ", getDescription()=" + getDescription() + ", getTarget()=" + getTarget() + ", getDataPreload()="
			+ getDataPreload() + ", toString()=" + super.toString() + ", getName()=" + getName() + "]";
	}
}
