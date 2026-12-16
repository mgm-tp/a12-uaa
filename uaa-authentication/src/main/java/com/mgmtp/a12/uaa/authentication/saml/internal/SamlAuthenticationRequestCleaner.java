// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import java.time.Instant;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

public class SamlAuthenticationRequestCleaner {

	private static final Logger LOGGER = LoggerFactory.getLogger(SamlAuthenticationRequestCleaner.class);

	private static int EXPIRATION_MINUTES = 30;

	@Inject
	private UAASaml2AuthenticationRequestRepository uaaAuthenticationRequestRepository;

	/**
	 * Run every 30 minutes
	 */
	@Scheduled(cron = "0 */30 * * * *")
	public void cleanExpiredAuthorizationCode() {
		LOGGER.info("Cleaning job has been started");
		long deletedRequests = uaaAuthenticationRequestRepository.loadAll()
			.stream()
			.filter(data -> Instant.now().isAfter(data.getCreationDate().plusSeconds(EXPIRATION_MINUTES * 60)))
			.map(data -> {
				uaaAuthenticationRequestRepository.delete(data);
				return Boolean.TRUE;
			}).count();
		LOGGER.info("Authentication request clean-up was done. [{}] requests has been deleted.", deletedRequests);
	}
}
