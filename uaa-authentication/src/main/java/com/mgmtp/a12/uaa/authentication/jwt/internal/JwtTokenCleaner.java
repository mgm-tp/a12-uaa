// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import com.mgmtp.a12.uaa.authentication.jwt.JwtTokenStorage;

public class JwtTokenCleaner {

	private static final Logger LOGGER = LoggerFactory.getLogger(JwtTokenCleaner.class);

	@Inject
	private JwtTokenStorage jwtTokenStorage;
	@Inject
	private JwtTokenVerifier jwtTokenVerifier;

	@Scheduled(cron = "0 0 0 * * *")
	public void cleanExpiredTokens() {
		LOGGER.info("Cleaning job has been started");
		long deletedTokens = jwtTokenStorage.loadAllTokens().stream()
			.filter(this::deleteExpiredTokens)
			.count();
		LOGGER.info("Token clean-up was done. [{}] tokens has been deleted.", deletedTokens);
	}

	private boolean deleteExpiredTokens(String token) {
		Boolean tokenExpired = jwtTokenVerifier.isTokenExpired(token);
		if (tokenExpired) {
			jwtTokenStorage.deleteToken(token);
		}
		return tokenExpired;
	}

}
