// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.integration.filter;

import java.io.IOException;

import jakarta.inject.Inject;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.mgmtp.a12.uaa.authentication.internal.AuthenticationTokenLocator;
import com.mgmtp.a12.uaa.authentication.internal.HeaderAuthenticationTokenLocator;
import com.mgmtp.a12.uaa.authentication.internal.TokenType;
import com.mgmtp.a12.uaa.authentication.jwt.JwtTokenData;
import com.mgmtp.a12.uaa.authentication.jwt.integration.BaseTestConfig;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenAuthenticationFilter;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenGenerator;
import com.mgmtp.a12.uaa.authentication.principal.UAAPrincipal;
import com.mgmtp.a12.uaa.authentication.security.login.internal.UAALoginEntryPoint;
import com.mgmtp.a12.uaa.authentication.utils.TokenTester;
import com.mgmtp.a12.uaa.authentication.utils.UserDataCreator;
import com.mgmtp.a12.uaa.authentication.utils.UserDataCreator.TestExtendedData;

@ExtendWith(SpringExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class JwtTokenAuthenticationFilterTest {

	@Inject
	private JwtTokenGenerator jwtTokenGenerator;

	@Inject
	private JwtTokenAuthenticationFilter headerJwtAuthenticationFilter;

	@BeforeAll
	public void setUp() {
		SecurityContextHolder.getContext().setAuthentication(null);
	}

	@Test
	public void testHeaderExistSupport() throws ServletException, IOException {
		UAAPrincipal<TestExtendedData> user = UserDataCreator.createUser("test", "N/A");
		JwtTokenData tokenData = jwtTokenGenerator.generateToken(user);

		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addHeader("Authorization", TokenType.UAABEARER + " " + tokenData.getToken());
		MockHttpServletResponse response = new MockHttpServletResponse();
		PrincipalExistingCheckFilter principalExistingCheckFilter = new PrincipalExistingCheckFilter(user);
		headerJwtAuthenticationFilter.doFilter(request, response, principalExistingCheckFilter);
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		Assertions.assertNotNull(authentication);
	}

	static class PrincipalExistingCheckFilter implements FilterChain {

		private UAAPrincipal<TestExtendedData> inputUser;

		public PrincipalExistingCheckFilter(UAAPrincipal<TestExtendedData> inputUser) {
			super();
			this.inputUser = inputUser;
		}

		@Override
		public void doFilter(ServletRequest request, ServletResponse response) {
			@SuppressWarnings("unchecked")
			UAAPrincipal<TestExtendedData> userDetails = (UAAPrincipal<TestExtendedData>) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
			//password is erased by spring - ProviderManager
			TokenTester.assertPrincipal(inputUser, userDetails, false, false);
		}
	}

	@Configuration
	static class TestConfig extends BaseTestConfig {
		@Bean
		public AuthenticationTokenLocator createHeaderJwtTokenLocator() {
			return new HeaderAuthenticationTokenLocator("Authorization", TokenType.UAABEARER);
		}

		@Bean
		public JwtTokenAuthenticationFilter createHeaderJwtAuthenticationFilter() {
			return new JwtTokenAuthenticationFilter(createHeaderJwtTokenLocator(),
				authenticationManager(createJwtTokenPrincipalCreator(), createJwtTokenVerifierSupport()), new UAALoginEntryPoint(401));
		}
	}

}
