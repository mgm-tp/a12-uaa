// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.spel.internal;

import java.io.Serializable;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import com.mgmtp.a12.uaa.authorization.AuthorizationDefinitionRepository;
import com.mgmtp.a12.uaa.authorization.model.Permission;

public class AbacPermissionEvaluator implements PermissionEvaluator {

	private SpelRuleExecutor uaaRuleExecutor;
	private AuthorizationDefinitionRepository authorizationDefinitionRepository;

	public AbacPermissionEvaluator(SpelRuleExecutor uaaRuleExecutor, AuthorizationDefinitionRepository authorizationDefinitionRepository) {
		this.uaaRuleExecutor = uaaRuleExecutor;
		this.authorizationDefinitionRepository = authorizationDefinitionRepository;
	}

	@Override
	public boolean hasPermission(Authentication auth, Object targetDomainObject, Object scope) {
		Set<Permission> permissions = authorizationDefinitionRepository.getPermissionsByScope(ObjectUtils.nullSafeToString(scope));
		Set<Permission> passedPermissions = permissions.stream()
			.filter(permission -> uaaRuleExecutor.executeRules(permission.getPolicies(), null))
			.collect(Collectors.toSet());
		return !CollectionUtils.isEmpty(passedPermissions);
	}

	@Override
	public boolean hasPermission(Authentication auth, Serializable targetId, String targetType, Object permission) {
		return false;
	}

}
