// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.ldap;

import java.util.Collections;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.ldap.core.DirContextAdapter;
import org.springframework.ldap.core.DirContextOperations;
import org.springframework.ldap.support.LdapNameBuilder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import com.mgmtp.a12.uaa.authentication.ldap.internal.UAALdapUserDetailMapper;
import com.mgmtp.a12.uaa.authentication.local.UAAExtendedPrincipalDataLoader;
import com.mgmtp.a12.uaa.authentication.principal.internal.UAALdapPrincipal;
import com.mgmtp.a12.uaa.authentication.utils.UserDataCreator;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class UAALdapUserDetailMapperTest {
	@Mock
	private DirContextOperations ctx;

	@Mock
	private UAAExtendedPrincipalDataLoader extendedPrincipalDataLoader;

	@InjectMocks
	private UAALdapUserDetailMapper userDetailMapper;

	@BeforeEach
	void setUp() {
		ReflectionTestUtils.setField(userDetailMapper, "extendedPrincipalDataLoader", Optional.of(extendedPrincipalDataLoader));
		LdapNameBuilder builder = LdapNameBuilder.newInstance("dc=jayway,dc=se")
			.add("ou", "People")
			.add("uid", "adam.skogman");

		String dn = builder.build().toString();

		ctx = new DirContextAdapter(dn);
		Mockito.when(extendedPrincipalDataLoader.loadExtendedPrincipalData(Mockito.anyString())).thenReturn(
			UserDataCreator.createTestSubData());
	}

	@Test
	public void mapUserFromContextText() {
		UserDetails userDetails = userDetailMapper.mapUserFromContext(ctx, "userName", Collections.emptyList());
		Assertions.assertEquals(UAALdapPrincipal.class, userDetails.getClass());
		Assertions.assertNotNull(((UAALdapPrincipal) userDetails).getExtendedPrincipalData());
	}

}
