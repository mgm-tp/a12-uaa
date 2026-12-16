// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import java.time.Instant;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.saml.AuthorizationCodeData;
import com.mgmtp.a12.uaa.authentication.saml.AuthorizationCodeStorage;

public class SamlAuthorizationCodeCleaner {

	@Inject
	private AuthenticationProperties authenticationProperties;

	private static final Logger LOGGER = LoggerFactory.getLogger(SamlAuthorizationCodeCleaner.class);

	@Inject
	private AuthorizationCodeStorage samlAuthorizationCodeStorage;

	/**
	 * Run every 5 seconds
	 */
	@Scheduled(cron = "*/5 * * * * *")
	public void cleanExpiredAuthorizationCode() {
		LOGGER.info("Cleaning job has been started");
		//loadAll() is not intended to be cached. This is fine since the job is sunning on each node and delete sync the cache
		long deletedTokens = samlAuthorizationCodeStorage.loadAll()
			.stream()
			.filter(this::isAuthorizationCodeExpired)
			.map(entry -> {
				samlAuthorizationCodeStorage.deleteAuthorizationCode(entry.getAuthorizationCode());
				return Boolean.TRUE;
			})
			.count();
		LOGGER.info("Clean-up job finished. [{}] tokens has been deleted.", deletedTokens);
	}

	private boolean isAuthorizationCodeExpired(AuthorizationCodeData authorizationCodeData) {
		Instant expirationTime =
			authorizationCodeData.getGeneratedTime().plusSeconds(authenticationProperties.getSaml().getAuthorizationCodeExpirationSeconds());
		return Instant.now().isAfter(expirationTime);
	}
}
