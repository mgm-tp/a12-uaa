// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authorization.internal.UAADelegatedUserDetail;
import com.mgmtp.a12.uaa.authorization.internal.UAAUserDetails;
import com.mgmtp.a12.uaa.authorization.internal.UserUtils;

@ExtendWith(MockitoExtension.class)
public class UserUtilTest {

	@Mock
	private SecurityContext securityContext;
	@Mock
	private Authentication authentication;
	@Mock
	private UserDetails userDetails;
	@Mock
	private UAAUserDetails uaaUserDetails;

	@BeforeEach
	void setUp() {
		SecurityContextHolder.setContext(securityContext);
	}

	@Test
	void checkResolveCurrentUserWithUserDetail() {
		//Mock getPrincipal is UserDetails
		Mockito.when(authentication.getPrincipal()).thenReturn(userDetails);
		Mockito.when(SecurityContextHolder.getContext().getAuthentication()).thenReturn(authentication);
		//Test
		Object result = UserUtils.resolveCurrentUser();
		Assertions.assertTrue(result instanceof UAADelegatedUserDetail);
	}

	@Test
	void checkResolveCurrentUserWithUAAUserDetails() {
		//Mock getPrincipal is UAAUserDetails
		Mockito.when(authentication.getPrincipal()).thenReturn(uaaUserDetails);
		Mockito.when(SecurityContextHolder.getContext().getAuthentication()).thenReturn(authentication);
		//Test
		Object result = UserUtils.resolveCurrentUser();
		Assertions.assertTrue(result instanceof UAAUserDetails);
	}

	@Test
	void checkResolveCurrentUserThrowException() {
		//Mock
		Mockito.when(authentication.getPrincipal()).thenReturn("UserString");
		Mockito.when(SecurityContextHolder.getContext().getAuthentication()).thenReturn(authentication);
		//Test
		Exception exception = Assertions.assertThrows(Exception.class, () -> UserUtils.resolveCurrentUser());
		Assertions.assertEquals("Wrong user type UserString", exception.getMessage());
	}
}