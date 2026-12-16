// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.internal.introspection;

import org.springframework.core.env.Environment;

import com.mgmtp.a12.uaa.authorization.internal.RuntimeAuthorizationDefinitionRepository;

public abstract class AbstractAuthorizationIntrospector implements AuthorizationIntrospector {

	protected final RuntimeAuthorizationDefinitionRepository authorizationDefRepository;
	protected final Environment environment;

	public AbstractAuthorizationIntrospector(RuntimeAuthorizationDefinitionRepository authorizationDefRepository, Environment environment) {
		this.authorizationDefRepository = authorizationDefRepository;
		this.environment = environment;
	}
}
