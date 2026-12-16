// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal.renew;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import com.mgmtp.a12.uaa.authentication.jwt.RenewTokenStorage;

public class RenewTokenCleaner {

	private static final Logger LOGGER = LoggerFactory.getLogger(RenewTokenCleaner.class);

	@Inject
	private RenewTokenStorage renewTokenStorage;

	@Inject
	private RenewTokenService renewTokenService;

	@Scheduled(cron = "0 0 1 * * *")
	public void cleanRenewTokenStorage() {
		long deletedCodeChallenges = renewTokenStorage.getCodeChallengeStored().keySet().stream()
			.filter(this::deleteCodeChallengeInvalid)
			.count();
		long deletedCodes = renewTokenStorage.getCodeStored().keySet().stream()
			.filter(this::deleteCodeInvalid)
			.count();
		long deletedTokenHints = renewTokenStorage.getTokenHintStored().keySet().stream()
			.filter(this::deleteTokenHintInvalid)
			.count();
		LOGGER.info("Renew token cleanup was done. {} codeChallenges, {} codes, {} tokenHints has been deleted",
			deletedCodeChallenges,
			deletedCodes,
			deletedTokenHints);
	}

	private boolean deleteCodeChallengeInvalid(String key) {
		boolean isInvalid = !renewTokenService.isCodeChallengeValid(key);
		if (isInvalid) {
			renewTokenStorage.removeCodeChallenge(key);
		}
		return isInvalid;
	}

	private boolean deleteCodeInvalid(String key) {
		boolean isInvalid = !renewTokenService.isCodeValid(key);
		if (isInvalid) {
			renewTokenStorage.removeCode(key);
		}
		return isInvalid;
	}

	private boolean deleteTokenHintInvalid(String key) {
		boolean isInvalid = !renewTokenService.isTokenHintValid(key);
		if (isInvalid) {
			renewTokenStorage.removeTokenHint(key);
		}
		return isInvalid;
	}
}
