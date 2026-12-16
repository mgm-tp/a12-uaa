// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.integration.local;

import java.util.Arrays;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.local.LocalAuthenticationService;
import com.mgmtp.a12.uaa.authentication.local.internal.LocalAuthenticationProvider;
import com.mgmtp.a12.uaa.authentication.principal.UAAPrincipal;
import com.mgmtp.a12.uaa.authentication.security.login.internal.TypedUsernamePasswordAuthenticationToken;
import com.mgmtp.a12.uaa.authentication.utils.UserDataCreator;

@ExtendWith(SpringExtension.class)
public class UAAAuthenticationProviderTest {

	@Inject
	LocalAuthenticationProvider uAAAuthenticationProvider;

	@Test
	public void testBadCredentialsExceptionSupport() {
		UAAPrincipal<UserDataCreator.TestExtendedData> userDetails = UserDataCreator.createUser("admin", "admin");
		TypedUsernamePasswordAuthenticationToken auth = new TypedUsernamePasswordAuthenticationToken(
			userDetails, null, AuthenticationType.LOCAL, userDetails.getAuthorities());
		Assertions.assertThrows(BadCredentialsException.class,
			() -> uAAAuthenticationProvider.authenticate(auth));
	}

	@Configuration
	static class TestConfig {
		@Bean
		public LocalAuthenticationProvider createUAAAuthenticationProvider() {
			return new LocalAuthenticationProvider();
		}

		@Bean
		public LocalAuthenticationService createUAALocalAuthenticationService() {
			return (userName, password) -> new UAAPrincipal("test", "password",
				Arrays.asList(new SimpleGrantedAuthority("role1"), new SimpleGrantedAuthority("role2")),
				1 / 0);
		}
	}
}
