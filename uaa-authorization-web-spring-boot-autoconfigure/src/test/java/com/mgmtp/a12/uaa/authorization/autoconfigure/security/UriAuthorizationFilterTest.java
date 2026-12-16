// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.autoconfigure.security;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletResponse;

import com.mgmtp.a12.uaa.authorization.AuthorizationService;
import com.mgmtp.a12.uaa.authorization.model.Permission;
import com.mgmtp.a12.uaa.authorization.security.PermissionCheckResult;

@ExtendWith(MockitoExtension.class)
public class UriAuthorizationFilterTest {

	@Mock
	public AuthorizationService authorizationService;

	@Mock
	public FilterChain filterChain;

	@Mock
	public HttpServletRequest request;

	@Test
	public void response_with_OK_status() throws ServletException, IOException {
		// Given
		String scopeName = "loadCompany_scope";
		UriAuthorizationFilter filter = new UriAuthorizationFilter(authorizationService, scopeName);
		HttpServletResponse response = new MockHttpServletResponse();
		
		PermissionCheckResult<Permission> permissionCheckResult = new PermissionCheckResult.Builder<Permission>(true, null).build();

		// When
		Mockito.when(authorizationService.checkPermissions(request, scopeName)).thenReturn(permissionCheckResult);

		// Execute
		filter.doFilter(request, response, filterChain);

		// Expected
		Assertions.assertEquals(HttpServletResponse.SC_OK, response.getStatus());
	}

	@Test
	public void response_with_FORBIDDEN_status() throws ServletException, IOException {
		// Given
		String scopeName = "loadCompany scope";
		UriAuthorizationFilter filter = new UriAuthorizationFilter(authorizationService, scopeName);
		HttpServletResponse response = new MockHttpServletResponse();

		PermissionCheckResult<Permission> permissionCheckResult = new PermissionCheckResult.Builder<Permission>(false, null).build();
		// When
		Mockito.when(authorizationService.checkPermissions(request, scopeName)).thenReturn(permissionCheckResult);

		// Execute
		filter.doFilter(request, response, filterChain);

		// Expected
		Assertions.assertEquals(HttpServletResponse.SC_FORBIDDEN, response.getStatus());
	}
}
