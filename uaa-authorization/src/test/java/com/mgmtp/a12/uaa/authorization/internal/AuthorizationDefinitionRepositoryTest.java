// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.internal;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.mgmtp.a12.uaa.authorization.AuthorizationDefinitionRepository;
import com.mgmtp.a12.uaa.authorization.model.AuthorizationDefinition;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class AuthorizationDefinitionRepositoryTest {

	@Test
	public void checkMainFileNotIncludePropertyPermission() {
		AuthorizationDefinition authorizationDefinition = new AuthorizationDefinition();
		InMemoryAuthorizationDefinitionDataHolder.initNewData(authorizationDefinition, null);
		AuthorizationDefinitionRepository authorizationDefinitionRepository2 = new RuntimeAuthorizationDefinitionRepository();
		Assertions.assertDoesNotThrow(authorizationDefinitionRepository2::getPropertyPermission);
		Assertions.assertEquals(authorizationDefinitionRepository2.getPropertyPermission().size(), 0);
		Assertions.assertTrue(InMemoryAuthorizationDefinitionDataHolder.getParent().getPropertyPermissions().isEmpty());

	}
}
