// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.backend;

import jakarta.inject.Inject;

import org.springframework.stereotype.Component;

@Component
public class TestJob {

	@Inject
	private TestService testService;

	@Inject
	private BackendAuthenticationService backendAuthenticationService;

	@Authenticated(username = "xyz")
	public void executeJob() {
		testService.executeFunction();
	}

	public void executeJobWithAPI() {
		backendAuthenticationService.executeWithBackendAuthentication("xyz", () -> {
			testService.executeFunction();
			return null;
		});

	}

}
