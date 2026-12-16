// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.internal;

import java.time.Duration;
import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;

/**
 * Scheduled clean-up of dead token records, delegated to {@link PatTokenStore#deleteExpired(Instant)}. Off unless
 * {@code mgmtp.a12.uaa.authentication.pat.cleanup.enabled} is set; the schedule is
 * {@code mgmtp.a12.uaa.authentication.pat.cleanup.cron}, the cutoff is derived from
 * {@code mgmtp.a12.uaa.authentication.pat.cleanup.retention}.
 * <p>
 * Every instance of a clustered application runs its own job, so the store has to tolerate a concurrent clean-up.
 */
public class PatTokenCleaner {

	private static final Logger LOGGER = LoggerFactory.getLogger(PatTokenCleaner.class);

	private final PatTokenStore tokenStore;

	private final Duration retention;

	public PatTokenCleaner(PatTokenStore tokenStore, Duration retention) {
		this.tokenStore = tokenStore;
		this.retention = retention;
	}

	@Scheduled(cron = "${mgmtp.a12.uaa.authentication.pat.cleanup.cron:0 0 0 * * *}")
	public void cleanUpTokens() {
		Instant cutoff = Instant.now().minus(retention);
		LOGGER.debug("Personal access token clean-up has been started, deleting records dead before [{}]", cutoff);
		int deleted = tokenStore.deleteExpired(cutoff);
		LOGGER.info("Personal access token clean-up was done. [{}] token records have been deleted.", deleted);
	}
}
