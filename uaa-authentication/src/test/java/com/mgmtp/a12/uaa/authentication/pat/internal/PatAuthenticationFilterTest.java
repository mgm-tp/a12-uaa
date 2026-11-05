/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED "AS IS" AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
package com.mgmtp.a12.uaa.authentication.pat.internal;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.AuthenticationEntryPoint;

import com.mgmtp.a12.uaa.authentication.internal.HeaderAuthenticationTokenLocator;
import com.mgmtp.a12.uaa.authentication.internal.TokenType;
import com.mgmtp.a12.uaa.authentication.pat.PatAuthentication;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PatAuthenticationFilterTest {

	private static final String WHITE_LISTED_URL = "/loadAllCompanies";

	private static final String RAW_TOKEN = "uaapat_tokenId_theSecret";

	@Mock
	private AuthenticationManager authenticationManager;

	@Mock
	private AuthenticationEntryPoint authenticationEntryPoint;

	@AfterEach
	void clearContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	void authenticatesATokenOnAWhiteListedUrl() throws Exception {
		Mockito.when(authenticationManager.authenticate(Mockito.any())).thenReturn(patAuthentication());
		MockHttpServletRequest request = request(WHITE_LISTED_URL);
		request.addHeader("Authorization", "PAT " + RAW_TOKEN);
		MockFilterChain chain = new MockFilterChain();

		filter().doFilter(request, new MockHttpServletResponse(), chain);

		Assertions.assertInstanceOf(PatAuthentication.class, SecurityContextHolder.getContext().getAuthentication());
		Assertions.assertNotNull(chain.getRequest(), "the chain has to continue after a successful authentication");
	}

	/**
	 * The scheme is compared ignoring case, because HTTP header values are not case sensitive by convention and clients
	 * write it either way.
	 */
	@Test
	void acceptsTheSchemeInAnyCase() throws Exception {
		Mockito.when(authenticationManager.authenticate(Mockito.any())).thenReturn(patAuthentication());
		MockHttpServletRequest request = request(WHITE_LISTED_URL);
		request.addHeader("Authorization", "pat " + RAW_TOKEN);

		filter().doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

		Assertions.assertNotNull(SecurityContextHolder.getContext().getAuthentication());
	}

	@Test
	void passesOnWhenNoAuthorizationHeaderIsPresent() throws Exception {
		MockFilterChain chain = new MockFilterChain();

		filter().doFilter(request(WHITE_LISTED_URL), new MockHttpServletResponse(), chain);

		Assertions.assertNull(SecurityContextHolder.getContext().getAuthentication());
		Assertions.assertNotNull(chain.getRequest());
		Mockito.verify(authenticationManager, Mockito.never()).authenticate(Mockito.any());
	}

	@Test
	void passesOnForAnotherAuthenticationScheme() throws Exception {
		MockHttpServletRequest request = request(WHITE_LISTED_URL);
		request.addHeader("Authorization", "Bearer someJwt");

		filter().doFilter(request, new MockHttpServletResponse(), new MockFilterChain());

		Mockito.verify(authenticationManager, Mockito.never()).authenticate(Mockito.any());
	}

	/**
	 * The white list is the whole access model of a personal access token: a token presented anywhere else has to be
	 * ignored, not rejected — the request continues and whatever authentication that URL expects applies.
	 */
	@Test
	void ignoresTheTokenOnAUrlThatIsNotWhiteListed() throws Exception {
		MockHttpServletRequest request = request("/pat");
		request.addHeader("Authorization", "PAT " + RAW_TOKEN);
		MockFilterChain chain = new MockFilterChain();

		filter().doFilter(request, new MockHttpServletResponse(), chain);

		Assertions.assertNull(SecurityContextHolder.getContext().getAuthentication());
		Assertions.assertNotNull(chain.getRequest());
		Mockito.verify(authenticationManager, Mockito.never()).authenticate(Mockito.any());
	}

	@Test
	void clearsTheContextAndCommencesTheEntryPointOnFailure() throws Exception {
		BadCredentialsException failure = new BadCredentialsException("Invalid or expired PAT");
		Mockito.when(authenticationManager.authenticate(Mockito.any())).thenThrow(failure);
		MockHttpServletRequest request = request(WHITE_LISTED_URL);
		request.addHeader("Authorization", "PAT " + RAW_TOKEN);
		MockFilterChain chain = new MockFilterChain();

		filter().doFilter(request, new MockHttpServletResponse(), chain);

		Assertions.assertNull(SecurityContextHolder.getContext().getAuthentication());
		Assertions.assertNull(chain.getRequest(), "a failed authentication must not continue the chain");
		Mockito.verify(authenticationEntryPoint).commence(Mockito.any(), Mockito.any(), Mockito.eq(failure));
	}

	private PatAuthenticationFilter filter() {
		return new PatAuthenticationFilter(new HeaderAuthenticationTokenLocator("Authorization", TokenType.PAT), "",
				List.of(WHITE_LISTED_URL), authenticationManager, authenticationEntryPoint);
	}

	private static MockHttpServletRequest request(String uri) {
		MockHttpServletRequest request = new MockHttpServletRequest("GET", uri);
		request.setServletPath(uri);
		return request;
	}

	private static PatAuthentication patAuthentication() {
		return new PatAuthentication("tokenId", new User("admin", "", List.of(new SimpleGrantedAuthority("Manager"))),
				List.of(new SimpleGrantedAuthority("Manager")));
	}
}
