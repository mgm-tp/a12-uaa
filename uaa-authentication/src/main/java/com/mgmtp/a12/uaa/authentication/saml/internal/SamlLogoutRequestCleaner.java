// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import java.time.Instant;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import com.mgmtp.a12.uaa.authentication.saml.UaaSaml2LogoutRequestRepository;

public class SamlLogoutRequestCleaner {

	private static final Logger LOGGER = LoggerFactory.getLogger(SamlAuthorizationCodeCleaner.class);

	@Inject
	private UaaSaml2LogoutRequestRepository uaaSaml2LogoutRequestRepository;

	/**
	 * Run every 30 seconds
	 */
	@Scheduled(cron = "*/30 * * * * *")
	public void cleanExpiredAuthorizationCode() {
		LOGGER.info("Cleaning job has been started");
		long deletedItems = uaaSaml2LogoutRequestRepository.loadAll()
			.stream()
			.filter(data -> Instant.now().isAfter(data.getExpirationDate()))
			.map(data -> {
				uaaSaml2LogoutRequestRepository.delete(data);
				return Boolean.TRUE;

			})
			.count();
		LOGGER.info("Clean-up job finished. [{}] items has been deleted.", deletedItems);
	}
}
