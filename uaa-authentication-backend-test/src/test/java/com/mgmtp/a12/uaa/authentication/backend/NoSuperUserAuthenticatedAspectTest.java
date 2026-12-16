// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.backend;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = { TestConfiguration.class })
@ActiveProfiles("no_super_user")
public class NoSuperUserAuthenticatedAspectTest {

	@Inject
	private TestJob testJob;

	@Test
	public void checkUser() {
		Assertions.assertThrows(AccessDeniedException.class, () -> testJob.executeJob());
	}
	
	@Test
	public void checkUserWithApi() {
		Assertions.assertThrows(AccessDeniedException.class, () -> testJob.executeJobWithAPI());
	}


}
