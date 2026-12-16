// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

import java.util.LinkedHashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonMerge;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import tools.jackson.databind.annotation.JsonDeserialize;

@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonPropertyOrder({
	"name",
	"description",
	"policies",
	"repositoryPolicies",
	"permissions",
	"propertyPermissions",
	"propertyRights"
})
public class AuthorizationDefinition extends NamedElement {

	@JsonProperty("description")
	private String description;

	@JsonMerge
	@JsonProperty("policies")
	@JsonDeserialize(as = LinkedHashSet.class)
	private Set<Policy> policies = new LinkedHashSet<>();

	@JsonMerge
	@JsonProperty("permissions")
	@JsonDeserialize(as = LinkedHashSet.class)
	private Set<Permission> permissions = new LinkedHashSet<>();

	@JsonMerge
	@JsonProperty("repositoryPolicies")
	@JsonDeserialize(as = LinkedHashSet.class)
	private Set<RepositoryPolicy> repositoryPolicies = new LinkedHashSet<>();

	@JsonMerge
	@JsonProperty("propertyPermissions")
	@JsonDeserialize(as = LinkedHashSet.class)
	private Set<PropertyPermission> propertyPermissions = new LinkedHashSet<>();

	@JsonMerge
	@JsonProperty("propertyRights")
	@JsonDeserialize(as = LinkedHashSet.class)
	private Set<PropertyRight> propertyRights = new LinkedHashSet<>();

	public String getDescription() {
		return description;
	}

	@Override
	void setName(String name) {
		if (getName() == null) {
			super.setName(name);
		}
	}

	void setDescription(String description) {
		if (this.description == null) {
			this.description = description;
		}
	}

	public Set<Policy> getPolicies() {
		return policies;
	}

	void setPolicies(Set<Policy> policies) {
		this.policies = policies;
	}

	public Set<Permission> getPermissions() {
		return permissions;
	}

	void setPermissions(Set<Permission> permissions) {
		this.permissions = permissions;
	}

	public Set<PropertyPermission> getPropertyPermissions() {
		return propertyPermissions;
	}

	void setPropertyPermissions(Set<PropertyPermission> propertyPermissions) {
		this.propertyPermissions = propertyPermissions;
	}

	public Set<PropertyRight> getPropertyRights() {
		return propertyRights;
	}

	void setPropertyRights(Set<PropertyRight> propertyRights) {
		this.propertyRights = propertyRights;
	}

	public Set<RepositoryPolicy> getRepositoryPolicies() {
		return repositoryPolicies;
	}

	void setRepositoryPolicies(Set<RepositoryPolicy> repositoryPolicies) {
		this.repositoryPolicies = repositoryPolicies;
	}

	@Override
	public String toString() {
		return super.toString() + "AuthorizationDefinition [description=" + description + ", policies=" + policies + ", permissions=" + permissions
			+ ", repositoryPolicies=" + repositoryPolicies + ", propertyPermissions=" + propertyPermissions + ", propertyRights=" + propertyRights + "]";
	}
}
