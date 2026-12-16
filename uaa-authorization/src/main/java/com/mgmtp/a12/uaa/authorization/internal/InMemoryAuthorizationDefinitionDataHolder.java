// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.internal;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import com.mgmtp.a12.uaa.authorization.model.AuthorizationDefinition;

public class InMemoryAuthorizationDefinitionDataHolder {

	private static final AtomicReference<AuthorizationDefinition> PARENT = new AtomicReference<>(new AuthorizationDefinition());
	private static final AtomicReference<AuthorizationDefinition> CHILD = new AtomicReference<>(new AuthorizationDefinition());

	public static void initNewData(AuthorizationDefinition newMain, AuthorizationDefinition newAdditional) {
		Optional.ofNullable(newMain).ifPresent(PARENT::set);
		Optional.ofNullable(newAdditional).ifPresentOrElse(CHILD::set, () -> CHILD.set(new AuthorizationDefinition()));
	}

	static AuthorizationDefinition getParent() {
		return PARENT.get();
	}

	static AuthorizationDefinition getChild() {
		return CHILD.get();
	}

	private InMemoryAuthorizationDefinitionDataHolder() {
	}
}
