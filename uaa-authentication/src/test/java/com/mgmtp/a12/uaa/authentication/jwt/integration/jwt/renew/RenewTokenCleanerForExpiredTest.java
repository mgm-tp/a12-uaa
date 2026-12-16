// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.integration.jwt.renew;

import java.time.Instant;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.mgmtp.a12.uaa.authentication.jwt.RenewTokenStorage;
import com.mgmtp.a12.uaa.authentication.jwt.encryption.internal.BypassingEncoder;
import com.mgmtp.a12.uaa.authentication.jwt.integration.BaseTestConfig;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenGenerator;
import com.mgmtp.a12.uaa.authentication.jwt.internal.renew.RenewTokenCleaner;
import com.mgmtp.a12.uaa.authentication.principal.UAAPrincipal;
import com.mgmtp.a12.uaa.authentication.utils.TokenTester;
import com.mgmtp.a12.uaa.authentication.utils.UserDataCreator;

@ExtendWith(SpringExtension.class)
public class RenewTokenCleanerForExpiredTest {

	@Inject
	private RenewTokenCleaner renewTokenCleaner;

	@Inject
	private RenewTokenStorage renewTokenStorage;

	@Inject
	private JwtTokenGenerator jwtTokenGenerator;

	@Test
	public void cleanRenewTokenStorageTest() throws InterruptedException {
		renewTokenStorage.storeCodeChallenge("code_challenge", calculateExpirationTime(2));
		Assertions.assertTrue(renewTokenStorage.loadCodeChallenge("code_challenge").isPresent());

		renewTokenStorage.storeCode("code", calculateExpirationTime(2));
		Assertions.assertTrue(renewTokenStorage.loadCode("code").isPresent());

		UAAPrincipal<UserDataCreator.TestExtendedData> user = UserDataCreator.createUser("test1", "password");
		String tokenHint = jwtTokenGenerator.generateToken(user).getToken();
		renewTokenStorage.storeTokenHint("code", tokenHint);
		Assertions.assertTrue(renewTokenStorage.loadTokenHintByCode("code").isPresent());

		Thread.sleep(3 * 1000);
		renewTokenCleaner.cleanRenewTokenStorage();
		Assertions.assertTrue(renewTokenStorage.loadCodeChallenge("code_challenge").isEmpty());
		Assertions.assertTrue(renewTokenStorage.loadCode("code").isEmpty());
		Assertions.assertTrue(renewTokenStorage.loadTokenHintByCode("code").isEmpty());
	}

	private String calculateExpirationTime(Integer renewalSeconds) {
		Instant expiration = Instant.now().plusSeconds(renewalSeconds);
		return String.valueOf(expiration.toEpochMilli());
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