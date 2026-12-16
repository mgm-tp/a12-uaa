// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import java.time.Instant;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import com.mgmtp.a12.uaa.authentication.saml.SamlJwtTokenStorage;

public class SamlJwtTokenCleaner {

	private static final Logger LOGGER = LoggerFactory.getLogger(SamlJwtTokenCleaner.class);

	@Inject
	private SamlJwtTokenStorage samlJwtTokenStorage;

	/**
	 * Run every 30 seconds
	 */
	@Scheduled(cron = "*/30 * * * * *")
	public void cleanExpiredAccessTokens() {
		LOGGER.info("Cleaning job has been started");
		long deletedItems = samlJwtTokenStorage.loadAll()
			.stream()
			.filter(data -> Instant.now().isAfter(data.getExpirationTime()))
			.map(data -> {
				LOGGER.debug("SAML session to token mapping removed [{}], exiration time: [{}] ", data.getSessionId(), data.getExpirationTime());
				samlJwtTokenStorage.deleteAccessToken(data.getSessionId());
				return Boolean.TRUE;

			})
			.count();
		LOGGER.info("Clean-up job finished. [{}] items has been deleted.", deletedItems);
	}
}
