// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

import java.util.LinkedHashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import tools.jackson.databind.annotation.JsonDeserialize;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
	"name",
	"description",
	"policy-refs",
	"policies",
	"rights-refs"
})
public class PropertyPermission extends PolicyAware implements PropertyPermissionExecutionCallback {

	private static final Logger LOGGER = LoggerFactory.getLogger(PropertyPermission.class);

	@JsonProperty("description")
	private String description;

	@JsonDeserialize(as = LinkedHashSet.class)
	@JsonProperty("rights-refs")
	private Set<String> rightsRefs = new LinkedHashSet<>();

	public String getDescription() {
		return description;
	}

	void setDescription(String description) {
		this.description = description;
	}

	public Set<String> getRightsRefs() {
		return rightsRefs;
	}

	void setRightsRef(Set<String> rightsRefs) {
		this.rightsRefs = rightsRefs;
	}

	@Override
	public String toString() {
		StringBuilder sb = new StringBuilder();
		sb.append(PropertyPermission.class.getName()).append('@').append(Integer.toHexString(System.identityHashCode(this))).append('[');
		sb.append("name");
		sb.append('=');
		sb.append(((this.getName() == null) ? "<null>" : this.getName()));
		sb.append(',');
		sb.append("description");
		sb.append('=');
		sb.append(((this.description == null) ? "<null>" : this.description));
		sb.append(',');
		sb.append("getPolicyRefs()");
		sb.append('=');
		sb.append(((this.getPolicyRefs() == null) ? "<null>" : this.getPolicyRefs()));
		sb.append(',');
		sb.append("getPolicies()");
		sb.append('=');
		sb.append(((this.getPolicies() == null) ? "<null>" : this.getPolicies()));
		sb.append(',');
		sb.append("rightsRefs");
		sb.append('=');
		sb.append(((this.rightsRefs == null) ? "<null>" : this.rightsRefs));
		sb.append(',');
		if (sb.charAt((sb.length() - 1)) == ',') {
			sb.setCharAt((sb.length() - 1), ']');
		} else {
			sb.append(']');
		}
		return sb.toString();
	}

	@Override
	public void rightExecuted(String name, boolean result, Set<String> updatedProperties, Set<String> invalidProperties) {
		LOGGER.debug("Property permission [%s] executed with result=[%s]; invalid properties: [%s]".formatted(name, result, invalidProperties));
	}
}
