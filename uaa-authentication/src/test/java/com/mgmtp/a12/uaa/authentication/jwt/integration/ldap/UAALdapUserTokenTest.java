// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.integration.ldap;

import java.util.Arrays;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.mgmtp.a12.uaa.authentication.jwt.integration.BaseTestConfig;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenGenerator;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenVerifier;
import com.mgmtp.a12.uaa.authentication.principal.internal.UAALdapPrincipal;
import com.mgmtp.a12.uaa.authentication.utils.TokenTester;
import com.mgmtp.a12.uaa.authentication.utils.UserDataCreator;
import com.mgmtp.a12.uaa.authentication.utils.UserDataCreator.TestExtendedData;

@ExtendWith(SpringExtension.class)
public class UAALdapUserTokenTest {

	@Inject
	private JwtTokenGenerator jwtTokenGenerator;

	@Inject
	private JwtTokenVerifier jwtTokenVerifier;

	@Test
	public void testUAALdapUserSerializerAndDeserializer() {
		UAALdapPrincipal<TestExtendedData> user =
			new UAALdapPrincipal<>("admin", "***", true, true, true, true,
				Arrays.asList(new SimpleGrantedAuthority("role1"), new SimpleGrantedAuthority("role2")),
				UserDataCreator.createTestSubData(), "testDN");
		String tokenString = jwtTokenGenerator.generateToken(user).getToken();
		UAALdapPrincipal<TestExtendedData> rtnUserDetails = (UAALdapPrincipal<TestExtendedData>) jwtTokenVerifier.unpackToken(tokenString).getPrincipal();
		TokenTester.assertPrincipal(user, rtnUserDetails);
		Assertions.assertEquals("testDN", rtnUserDetails.getDn());
		Assertions.assertEquals(UAALdapPrincipal.class, rtnUserDetails.getClass());
	}

	@Configuration
	static class TestConfig extends BaseTestConfig {

	}
}
