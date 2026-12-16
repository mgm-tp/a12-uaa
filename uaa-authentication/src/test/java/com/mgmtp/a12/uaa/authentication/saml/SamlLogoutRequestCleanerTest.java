// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml;

import java.util.Collection;

import jakarta.inject.Inject;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.internal.AuthenticationTokenLocator;
import com.mgmtp.a12.uaa.authentication.internal.HeaderAuthenticationTokenLocator;
import com.mgmtp.a12.uaa.authentication.internal.TokenType;
import com.mgmtp.a12.uaa.authentication.jwt.encryption.internal.BypassingEncoder;
import com.mgmtp.a12.uaa.authentication.jwt.integration.BaseTestConfig;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenGenerator;
import com.mgmtp.a12.uaa.authentication.saml.internal.SamlLogoutRequestCleaner;
import com.mgmtp.a12.uaa.authentication.saml.internal.SimpleSamlLogoutRequestRepository;
import com.mgmtp.a12.uaa.authentication.utils.TokenTester;

@ExtendWith(SpringExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class SamlLogoutRequestCleanerTest {

	@Inject
	private UaaSaml2LogoutRequestRepository saml2LogoutRequestRepository;
	@Inject
	private SamlLogoutRequestCleaner samlLogoutRequestCleaner;
	@Inject
	private JwtTokenGenerator jwtTokenGenerator;

	private SamlLogoutSupportTest samlLogoutSupport;

	@BeforeEach
	void setUp() {
		samlLogoutSupport = new SamlLogoutSupportTest(saml2LogoutRequestRepository, jwtTokenGenerator);
	}

	@AfterAll
	public void cleanUp() throws IllegalArgumentException, IllegalAccessException {
		//we have to clear because static field is shared between tests
		saml2LogoutRequestRepository.loadAll().stream()
			.forEach(saml2LogoutRequestRepository::delete);
	}

	@Test
	public void cleanerTest() throws Exception {
		String relayState = "relayState_XX_007";
		samlLogoutSupport.saveLogoutRequest(relayState);

		Collection<LogoutRequestData> allData = saml2LogoutRequestRepository.loadAll();
		Assertions.assertEquals(1, allData.size());

		samlLogoutRequestCleaner.cleanExpiredAuthorizationCode();
		allData = saml2LogoutRequestRepository.loadAll();

		Assertions.assertEquals(0, allData.size());

	}

	@Configuration
	static class TestConfig extends BaseTestConfig {

		@Bean
		@Primary
		public JwtTokenGenerator createJwtTokenGeneratorSupport() {
			return TokenTester.getJwtTokenGeneratorSupport(new BypassingEncoder(), 0, false);
		}

		@Bean
		public SimpleSamlLogoutRequestRepository createSimpleSamlLogoutRequestRepository() {
			return new SimpleSamlLogoutRequestRepository(createauAuthenticationTokenLocator(), createJwtTokenVerifierSupport());
		}

		@Bean
		public AuthenticationTokenLocator createauAuthenticationTokenLocator() {
			return new HeaderAuthenticationTokenLocator("Authorization", TokenType.UAABEARER);
		}

		@Bean
		public SamlLogoutRequestCleaner createSamlLogoutRequestCleaner() {
			return new SamlLogoutRequestCleaner();
		}

		@Override
		@Bean
		public AuthenticationProperties createAuthenticationProperties() {
			AuthenticationProperties properties = new AuthenticationProperties();
			properties.setJwt(new AuthenticationProperties.JwtProperties());
			properties.getJwt().setExpirationSeconds(0);
			return properties;
		}

	}

}
