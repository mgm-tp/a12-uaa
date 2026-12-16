// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.integration.jwt;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.mgmtp.a12.uaa.authentication.jwt.JwtTokenStorage;
import com.mgmtp.a12.uaa.authentication.jwt.integration.BaseTestConfig;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenCleaner;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenGenerator;
import com.mgmtp.a12.uaa.authentication.principal.UAAPrincipal;
import com.mgmtp.a12.uaa.authentication.utils.UserDataCreator;

@ExtendWith(SpringExtension.class)
public class JwtTokenCleanerForNotExpiredTokenTest {

	@Inject
	private JwtTokenGenerator jwtTokenGenerator;

	@Inject
	private JwtTokenStorage jwtTokenStorage;

	@Inject
	private JwtTokenCleaner jwtTokenCleaner;

	@Test
	public void testRemoveTokenExpiration() {
		UAAPrincipal<UserDataCreator.TestExtendedData> user = UserDataCreator.createUser("test1", "password");
		String tokenString = jwtTokenGenerator.generateToken(user).getToken();
		jwtTokenStorage.storeToken(tokenString);
		Assertions.assertTrue(jwtTokenStorage.loadToken(tokenString).isPresent());
		jwtTokenCleaner.cleanExpiredTokens();
		Assertions.assertTrue(jwtTokenStorage.loadToken(tokenString).isPresent());
	}

	@Configuration
	static class TestConfig extends BaseTestConfig {
	}
}
