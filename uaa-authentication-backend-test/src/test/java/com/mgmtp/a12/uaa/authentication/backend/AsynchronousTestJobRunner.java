// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.backend;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import jakarta.inject.Inject;

import org.springframework.stereotype.Component;

@Component
public class AsynchronousTestJobRunner {

	@Inject
	private TestService testService;

	@Inject
	private BackendAuthenticationService backendAuthenticationService;

	@Authenticated(username = "xyz")
	public void executeJob() throws InterruptedException, ExecutionException {
		executeInThread(() -> testService.executeFunction());
	}

	public void executeJobWithAPI() throws InterruptedException, ExecutionException {

		backendAuthenticationService.executeWithBackendAuthentication("xyz", () -> {
			try {
				executeInThread(() -> testService.executeFunction());
			} catch (Exception e) {
				throw new RuntimeException(e);
			}
			return null;
		});
	}

	private void executeInThread(Runnable function) throws InterruptedException, ExecutionException {
		ExecutorService executorService = Executors.newFixedThreadPool(5);
		CompletableFuture<Void> completableFuture = CompletableFuture.runAsync(() -> function.run(), executorService);
		completableFuture.get();

	}

}
