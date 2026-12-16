// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.token.internal;

import java.util.List;
import java.util.concurrent.ScheduledFuture;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.mgmtp.a12.uaa.client.rest.auth.TokenRefresher;
import com.mgmtp.a12.uaa.client.rest.auth.internal.store.AtomicAuthorizationDataStore;

@ExtendWith(MockitoExtension.class)
public class RefreshTokenSchedulerTest {

	private static final Integer MAXIMUM_RETRIES = 2;

	private Integer tokenRenewInSeconds = 50;
	private List<ScheduledFuture<?>> futures;
	@Mock
	private TokenRefresher tokenRefresher;

	@Test
	void scheduleTokenRenewalTest() {
		try (RefreshTokenScheduler scheduler = new RefreshTokenScheduler()) {
			//Cleanup all schedule
			ScheduledFuture<?> scheduledFuture =
				scheduler.scheduleTokenRenewal(tokenRefresher, new AtomicAuthorizationDataStore(), tokenRenewInSeconds, MAXIMUM_RETRIES);
			assert scheduledFuture != null;
			Assertions.assertFalse(scheduledFuture.isCancelled());
			futures = getScheduledFutureList(scheduler);
			Assertions.assertEquals(1, futures.size());
			scheduler.stopTokenRenewal();
			Assertions.assertTrue(scheduledFuture.isCancelled());
			futures = getScheduledFutureList(scheduler);
			Assertions.assertEquals(0, futures.size());
		}
	}

	// Closing one scheduler must not disable the token renewal of any other one.
	@Test
	void schedulersAreIndependentOfEachOther() {
		try (RefreshTokenScheduler closedScheduler = new RefreshTokenScheduler();
			RefreshTokenScheduler survivingScheduler = new RefreshTokenScheduler()) {

			closedScheduler.close();

			ScheduledFuture<?> scheduledFuture =
				survivingScheduler.scheduleTokenRenewal(tokenRefresher, new AtomicAuthorizationDataStore(), tokenRenewInSeconds, MAXIMUM_RETRIES);

			Assertions.assertNotNull(scheduledFuture);
			Assertions.assertFalse(scheduledFuture.isCancelled());
		}
	}

	// Scheduling on a closed scheduler must degrade to no renewal instead of throwing.
	@Test
	void scheduleOnClosedSchedulerReturnsNullInsteadOfThrowing() {
		RefreshTokenScheduler scheduler = new RefreshTokenScheduler();
		scheduler.close();

		Assertions.assertNull(
			scheduler.scheduleTokenRenewal(tokenRefresher, new AtomicAuthorizationDataStore(), tokenRenewInSeconds, MAXIMUM_RETRIES));
	}

	@SuppressWarnings("unchecked")
	private List<ScheduledFuture<?>> getScheduledFutureList(RefreshTokenScheduler scheduler) {
		return (List<ScheduledFuture<?>>) ReflectionTestUtils.getField(scheduler, "futures");
	}

}