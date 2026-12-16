// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.backend;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = { TestConfiguration.class })
@ActiveProfiles("default")
public class ChildThreadAuthenticatedAspectTest {

	@Inject
	private AsynchronousTestJobRunner asynchronousTestJobRunner;
	@Inject
	private AnnotatedAsynchronousTestJobRunner annotatedAsynchronousTestJobRunner;

	static {
		// This configuration most likely overrides the strategy in all tests.
		// Currently, there is no way to override it only for this test, because AbstractSecurityInterceptor directly references the strategy
		// instead of retrieving it from SecurityContextHolder. Therefore, this configuration has no effect.
		System.setProperty("spring.security.strategy", "MODE_INHERITABLETHREADLOCAL");
	}

	@Test
	public void checkUser() {
		try {
			asynchronousTestJobRunner.executeJob();
		} catch (Exception e) {
			Assertions.fail("no user", e);
		}
	}

	@Test
	public void checkUserWithAPI() {
		try {
			asynchronousTestJobRunner.executeJobWithAPI();
		} catch (Exception e) {
			Assertions.fail("no user", e);
		}

	}

	@Test
	public void checkUserAnnotatedAsync() {
		try {
			annotatedAsynchronousTestJobRunner.executeJob();
		} catch (Exception e) {
			Assertions.fail("no user", e);
		}
	}

	@Test
	public void checkUserWithAPIAndAnnotatedAsync() {
		try {
			annotatedAsynchronousTestJobRunner.executeJobWithAPI();
		} catch (Exception e) {
			Assertions.fail("no user", e);
		}

	}

}
