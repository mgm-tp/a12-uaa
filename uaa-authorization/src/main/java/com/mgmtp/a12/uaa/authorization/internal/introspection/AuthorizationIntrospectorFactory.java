// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.internal.introspection;

import java.util.List;

import org.springframework.core.env.Environment;

import com.mgmtp.a12.uaa.authorization.internal.RuntimeAuthorizationDefinitionRepository;

public class AuthorizationIntrospectorFactory {

	private final RuntimeAuthorizationDefinitionRepository authorizationDefRepository;
	private final Environment environment;

	private AuthorizationIntrospectorFactory(RuntimeAuthorizationDefinitionRepository authorizationDefRepository, Environment environment) {
		this.authorizationDefRepository = authorizationDefRepository;
		this.environment = environment;
	}

	public static AuthorizationIntrospectorFactory getInstance(RuntimeAuthorizationDefinitionRepository authorizationDefRepository, Environment environment) {
		return new AuthorizationIntrospectorFactory(authorizationDefRepository, environment);
	}

	public List<AuthorizationIntrospector> allIntrospectors() {
		return List.of(getScopeIntrospector());
	}

	public AuthorizationIntrospector getScopeIntrospector() {
		return new ScopeIntrospector(authorizationDefRepository, this.environment);
	}
}
