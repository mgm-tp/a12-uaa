// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization;

import java.util.Optional;
import java.util.Set;

import com.mgmtp.a12.uaa.authorization.model.Permission;
import com.mgmtp.a12.uaa.authorization.model.Policy;
import com.mgmtp.a12.uaa.authorization.model.PropertyPermission;
import com.mgmtp.a12.uaa.authorization.model.RepositoryPolicy;
import com.mgmtp.a12.uaa.authorization.model.Rights;

public interface AuthorizationDefinitionRepository {

	Set<Permission> getPermissionsByScope(String scopeName);

	Optional<Policy> getPolicyByName(String policyName);

	Optional<RepositoryPolicy> getRepositoryPolicyByName(String policyName);

	Set<PropertyPermission> getPropertyPermission();

	Set<Rights> getPropertyRightsByNames(Set<String> names);

	Set<Permission> getPermissions();

}
