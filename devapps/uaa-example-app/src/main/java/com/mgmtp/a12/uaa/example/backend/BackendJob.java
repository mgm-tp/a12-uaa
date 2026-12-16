// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.backend;

import jakarta.inject.Inject;

import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.backend.Authenticated;

@Component
@Profile("uaa_backend")
public class BackendJob {

	@Inject
	private BackendTask backendTask;

	@Scheduled(cron = "*/50 * * * * *")
	@Authenticated(username = "admin")
	public void backendJob() {
		backendTask.executeTask();
	}

}
