// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.backend;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class AsyncTestService {

	private static final Logger LOGGER = LoggerFactory.getLogger(AsyncTestService.class);

	@Async
	@PreAuthorize("hasUAAPermission('Test Scope')")
	public void executeFunction() {
		SecurityContext securityContext = SecurityContextHolder.getContext();
		LOGGER.info("Function executed with strategy [{}] and principal [{}] ", SecurityContextHolder.getContextHolderStrategy().getClass().getSimpleName(),
			securityContext.getAuthentication());
	}
}
