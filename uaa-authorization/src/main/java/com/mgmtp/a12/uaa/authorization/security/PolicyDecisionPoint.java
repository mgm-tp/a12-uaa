// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security;

import java.util.Set;

import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authorization.model.PolicyAware;
import com.mgmtp.a12.uaa.authorization.model.PropertyPermission;

public interface PolicyDecisionPoint {

	<T extends PolicyAware> PermissionCheckResult<T> hasPermission(Object resource, Set<T> permissionsDef);

	<T extends PolicyAware> Set<String> evaluateRepositoryPermissions(Object resource, Set<T> permissionsDef);

	PermissionCheckResult<PropertyPermission> checkPropertyPermissionsAndMaskData(Object resource, UserDetails principal,
		Set<PropertyPermission> propertyPermissions);

	Boolean checkPropertyPermissionsForChanges(Object persistedResource, Object updatedResource, UserDetails principal,
		Set<PropertyPermission> propertyPermissions);

}
