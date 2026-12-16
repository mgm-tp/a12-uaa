// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.backend;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = { TestConfiguration.class })
@ActiveProfiles("default")
public class PassingAuthenticatedAspectTest {

	@Inject
	private TestJob testJob;

	@Test
	public void checkUser() {
		testJob.executeJob();
	}
	
	@Test
	public void checkUserWithAPI() {
		testJob.executeJobWithAPI();
	}
	
	@Test
	public void checkOriginalUser() {
		Authentication auth = new UsernamePasswordAuthenticationToken("principal", "credentials");
		SecurityContextHolder.getContext().setAuthentication(auth);
		testJob.executeJob();
		Assertions.assertEquals(auth, SecurityContextHolder.getContext().getAuthentication());
	}

}
