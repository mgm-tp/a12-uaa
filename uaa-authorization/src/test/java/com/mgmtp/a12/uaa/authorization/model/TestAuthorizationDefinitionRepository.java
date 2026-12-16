// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

import com.mgmtp.a12.uaa.authorization.AuthorizationDefinitionRepository;

public class TestAuthorizationDefinitionRepository implements AuthorizationDefinitionRepository{

	@Override
	public Set<Permission> getPermissionsByScope(String scopeName) {
		return null;
	}

	@Override
	public Optional<Policy> getPolicyByName(String policyName) {
		return Optional.empty();
	}

	@Override
	public Optional<RepositoryPolicy> getRepositoryPolicyByName(String policyName) {
		return Optional.empty();
	}

	@Override
	public Set<PropertyPermission> getPropertyPermission() {
		return null;
	}

	@Override
	public Set<Rights> getPropertyRightsByNames(Set<String> names) {
		Set<Rights> rights = new LinkedHashSet<>();
		Rights right = new Rights();
		right.setRead(Set.of("R1", "name", "R3"));
		right.setWrite(Set.of("description", "W2", "W3", "primaryAddress"));
		rights.add(right);
		return rights;
	}

	@Override
	public Set<Permission> getPermissions() {
		return null;
	}
}
