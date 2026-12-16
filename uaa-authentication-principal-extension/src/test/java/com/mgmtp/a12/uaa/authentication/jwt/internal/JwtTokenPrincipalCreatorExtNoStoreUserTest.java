// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal;

import java.util.Arrays;
import java.util.Collections;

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
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.ExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalAdapter;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalProcessor;
import com.mgmtp.a12.uaa.authentication.principal.internal.PrincipalExtensionAdapter;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class JwtTokenPrincipalCreatorExtNoStoreUserTest {
	@Mock
	private PrincipalProcessor principalProcessor;
	@InjectMocks
	private PrincipalAdapter<?> principalFactory = new PrincipalExtensionAdapter();

	@BeforeEach
	public void setIUp() {
		Mockito.when(principalProcessor.createPrincipal(Mockito.anyString(), Mockito.anyCollection(), Mockito.any()))
			.thenReturn((AbstractExtendedPrincipal) new ExtendedPrincipal("admin", "***", Arrays.asList(new SimpleGrantedAuthority("test"))));
	}

	@Test
	public void testDefaultCreatePrincipal() {
		UserDetails rtnUserDetails = principalFactory.createPrincipal("admin", Collections.emptyList());
		Assertions.assertTrue(rtnUserDetails instanceof AbstractExtendedPrincipal<?>);
	}
}
