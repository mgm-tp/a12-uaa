// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.integration.jwt;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.mgmtp.a12.uaa.authentication.jwt.JwtTokenStorage;
import com.mgmtp.a12.uaa.authentication.jwt.encryption.internal.BypassingEncoder;
import com.mgmtp.a12.uaa.authentication.jwt.integration.BaseTestConfig;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenCleaner;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenGenerator;
import com.mgmtp.a12.uaa.authentication.principal.UAAPrincipal;
import com.mgmtp.a12.uaa.authentication.utils.TokenTester;
import com.mgmtp.a12.uaa.authentication.utils.UserDataCreator;

@ExtendWith(SpringExtension.class)
public class JwtTokenCleanerForExpiredTokenTest {

	@Inject
	private JwtTokenGenerator jwtGeneratorTokenSupport;

	@Inject
	private JwtTokenStorage jwtTokenStorage;

	@Inject
	private JwtTokenCleaner jwtTokenCleaner;

	@Test
	public void testRemoveTokenExpiration() throws InterruptedException {
		UAAPrincipal<UserDataCreator.TestExtendedData> user = UserDataCreator.createUser("test1", "password");
		String tokenString = jwtGeneratorTokenSupport.generateToken(user).getToken();
		jwtTokenStorage.storeToken(tokenString);
		Assertions.assertTrue(jwtTokenStorage.loadToken(tokenString).isPresent());
		Thread.sleep(3 * 1000);
		jwtTokenCleaner.cleanExpiredTokens();
		Assertions.assertTrue(jwtTokenStorage.loadToken(tokenString).isEmpty());
	}

	@Configuration
	static class TestConfig extends BaseTestConfig {

		@Bean
		@Primary
		public JwtTokenGenerator createJwtTokenGeneratorSupport() {
			return TokenTester.getJwtTokenGeneratorSupport(new BypassingEncoder(), 1, true);
		}
	}
}
