// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.backend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@Profile("uaa_backend")
public class BackendTask {

	private static final Logger LOGGER = LoggerFactory.getLogger(BackendTask.class);

	@PreAuthorize("hasUAAPermission('Backend Task')")
	public void executeTask() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		LOGGER.info("Backend task has been executed by a user: %s".formatted(authentication.getName()));
	}

}
