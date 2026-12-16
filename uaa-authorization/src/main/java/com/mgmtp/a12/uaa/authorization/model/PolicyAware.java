// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

import java.util.LinkedHashSet;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.annotation.JsonProperty;

import tools.jackson.databind.annotation.JsonDeserialize;

public class PolicyAware extends NamedElement implements PermissionExecutionCallback {

	private static final Logger LOGGER = LoggerFactory.getLogger(PolicyAware.class);

	@JsonProperty("policies")
	@JsonDeserialize(as = LinkedHashSet.class)
	private Set<String> policies = new LinkedHashSet<>();

	@JsonProperty("policy-refs")
	@JsonDeserialize(as = LinkedHashSet.class)
	private Set<String> policyRefs = new LinkedHashSet<>();

	@JsonProperty("repository-refs")
	@JsonDeserialize(as = LinkedHashSet.class)
	private Set<String> repositoryRefs = new LinkedHashSet<>();

	public Set<String> getPolicies() {
		return policies;
	}

	void setPolicies(Set<String> policies) {
		this.policies = policies;
	}

	public Set<String> getPolicyRefs() {
		return policyRefs;
	}

	void setPolicyRefs(Set<String> policyRefs) {
		this.policyRefs = policyRefs;
	}

	public Set<String> getRepositoryRefs() {
		return repositoryRefs;
	}

	void setRepositoryRefs(Set<String> repositoryRefs) {
		this.repositoryRefs = repositoryRefs;
	}

	@Override
	public void permissionExecuted(String name, Object result) {
		LOGGER.debug("Permission [%s] executed with result=[%s]".formatted(name, result));
	}
}
