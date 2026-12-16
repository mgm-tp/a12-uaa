// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.token.internal;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.TokenRefresher;

public class RefreshTokenScheduler implements AutoCloseable {

	private static final Logger LOGGER = LoggerFactory.getLogger(RefreshTokenScheduler.class);

	private static final String THREAD_NAME = "uaa-token-renewal";

	private final ScheduledExecutorService scheduledExecutorService;
	private final List<ScheduledFuture<?>> futures = new CopyOnWriteArrayList<>();

	public RefreshTokenScheduler() {
		this.scheduledExecutorService = Executors.newSingleThreadScheduledExecutor(runnable -> {
			Thread thread = new Thread(runnable, THREAD_NAME);
			thread.setDaemon(true);
			return thread;
		});
	}

	/**
	 * Creates and executes schedule for renew token.
	 * @param refresher the token refresher to execute.
	 * @param tokenRenewInSeconds How many seconds before token expiration to start silent renewal.
	 * @return a ScheduledFuture representing pending completion of the task, or {@code null} if none could be scheduled.
	 */
	public ScheduledFuture<?> scheduleTokenRenewal(TokenRefresher refresher, AuthorizationDataStore authorizationDataStore, Integer tokenRenewInSeconds,
		int retries) {
		if (scheduledExecutorService.isShutdown()) {
			LOGGER.warn("The token renewal scheduler is already closed, no renewal is scheduled. "
				+ "An acquired token stays valid but will not be renewed automatically.");
			return null;
		}
		ReschedulingCallable callable =
			new ReschedulingCallable(refresher::refreshAuthorizationData, authorizationDataStore, retries, scheduledExecutorService, tokenRenewInSeconds);
		LOGGER.info("Registered token renewal job.");
		ScheduledFuture<?> schedule = callable.schedule();
		if (schedule != null) {
			futures.add(schedule);
		}
		return schedule;
	}

	/**
	 * Stops and removes all of the scheduled futures.
	 */
	public void stopTokenRenewal() {
		futures.forEach(future -> future.cancel(true));
		futures.clear();
		LOGGER.info("The token renewal job has been canceled.");
	}

	/**
	 * Shuts the scheduler down. It cannot be reused afterwards.
	 */
	@Override
	public void close() {
		stopTokenRenewal();
		scheduledExecutorService.shutdownNow();
	}

}
