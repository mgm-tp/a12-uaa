// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.integration.filter;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.mgmtp.a12.uaa.authentication.jwt.JwtTokenData;
import com.mgmtp.a12.uaa.authentication.jwt.integration.BaseTestConfig;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenGenerator;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenPrincipalCreator;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenVerifier;
import com.mgmtp.a12.uaa.authentication.principal.UAAPrincipal;
import com.mgmtp.a12.uaa.authentication.utils.TokenTester;
import com.mgmtp.a12.uaa.authentication.utils.UserDataCreator;
import com.mgmtp.a12.uaa.authentication.utils.UserDataCreator.TestExtendedData;

@ExtendWith(SpringExtension.class)
public class JwtTokenPrincipalCreatorWithoutSerializedPrincipalTest {

	@Inject
	private JwtTokenPrincipalCreator jwtTokenPrincipalCreator;

	@Inject
	private JwtTokenGenerator jwtTokenGenerator;

	@Inject
	private JwtTokenVerifier jwtTokenVerifier;

	@Test
	public void testGetPrincipalFromServiceSupport() {
		UAAPrincipal<TestExtendedData> user = UserDataCreator.createUser("test", "password");
		JwtTokenData tokenData = jwtTokenVerifier.unpackToken(jwtTokenGenerator.generateToken(user).getToken());
		UAAPrincipal<TestExtendedData> rtnUserDetails = (UAAPrincipal<TestExtendedData>) jwtTokenPrincipalCreator.createPrincipal(tokenData);
		Assertions.assertNotEquals(user.getPassword(), rtnUserDetails.getPassword());
		TokenTester.assertPrincipal(user, rtnUserDetails);
		Assertions.assertEquals(rtnUserDetails.getAuthorities().size(), user.getAuthorities().size());
	}

	@Configuration
	static class TestConfig extends BaseTestConfig {
	}
}
