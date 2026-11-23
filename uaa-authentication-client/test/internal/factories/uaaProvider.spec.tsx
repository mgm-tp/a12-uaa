/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License - EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED "AS IS" AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
import "isomorphic-fetch";
import React, { StrictMode } from "react";
import { render, cleanup, waitFor } from "@testing-library/react";
import { expect } from "chai";
import fetchMock from "fetch-mock";
import sinon, { SinonSandbox, SinonFakeTimers } from "sinon";
import { Store } from "redux";

import {
	AuthenticationType,
	SessionStorageKeys,
	UaaClient,
	UaaProvider
} from "../../../src/index.js";
import { LocalClient } from "../../../src/internal/factories/index.js";
import { TokenManagement } from "../../../src/internal/tokenManagement.js";
import { sessionStorage } from "../../../src/internal/utils/index.js";

import createUaaStore from "../authenticating/reduxSetup.js";
import { uaaClientConfiguration } from "../authenticating/appSetup.js";

describe("UaaProvider lifecycle", function () {
	let sandbox: SinonSandbox;

	beforeEach(function () {
		sandbox = sinon.createSandbox();
		// Any restore request fails silently (bootstrap swallows the error); we
		// only assert on how often restore / teardown are triggered.
		fetchMock.mock("*", 401);
		UaaClient.init(uaaClientConfiguration);
		// Drive the LOCAL auto-login restore branch of bootstrap.
		sessionStorage.setItem(
			SessionStorageKeys.AUTHENTICATION_TYPE,
			AuthenticationType.LOCAL
		);
	});

	afterEach(function () {
		cleanup();
		sandbox.restore();
		fetchMock.reset();
		sessionStorage.clear();
	});

	it("restores only once under React.StrictMode", async function () {
		const store: Store = createUaaStore();
		const restoreSpy = sandbox.spy(
			LocalClient.getInstance(),
			"restoreAuthenticationState"
		);

		render(
			<StrictMode>
				<UaaProvider store={store} />
			</StrictMode>
		);

		await waitFor(() => expect(restoreSpy.called).to.be.true);
		// StrictMode mounts, unmounts, then mounts again; the shared bootstrap
		// promise keeps the restore (and its UAA/LOGGED_IN dispatch) at one run.
		expect(restoreSpy.callCount).to.equal(1);
	});

	it("does not stop the token service on a StrictMode remount", async function () {
		const clock: SinonFakeTimers = sandbox.useFakeTimers();
		const store: Store = createUaaStore();
		const stopSpy = sandbox.spy(
			TokenManagement.getInstance(),
			"stopService"
		);

		render(
			<StrictMode>
				<UaaProvider store={store} />
			</StrictMode>
		);
		// The StrictMode remount cancels the deferred teardown scheduled by the
		// intermediate unmount, so the token service keeps running.
		await clock.tickAsync(5);

		expect(stopSpy.called).to.be.false;
	});

	it("tears down on a real unmount and sets up again on remount", async function () {
		const clock: SinonFakeTimers = sandbox.useFakeTimers();
		const store: Store = createUaaStore();
		const restoreSpy = sandbox.spy(
			LocalClient.getInstance(),
			"restoreAuthenticationState"
		);
		const stopSpy = sandbox.spy(
			TokenManagement.getInstance(),
			"stopService"
		);

		const { unmount } = render(<UaaProvider store={store} />);
		await clock.tickAsync(1);
		expect(restoreSpy.callCount).to.equal(1);

		unmount();
		await clock.tickAsync(1);
		// A genuine unmount lets the deferred teardown fire.
		expect(stopSpy.calledOnce).to.be.true;

		// The next mount for the same store sets everything up again.
		render(<UaaProvider store={store} />);
		await clock.tickAsync(1);
		expect(restoreSpy.callCount).to.equal(2);
	});

	it("keeps the new store's services alive on a store swap", async function () {
		const clock: SinonFakeTimers = sandbox.useFakeTimers();
		const storeA: Store = createUaaStore();
		const storeB: Store = createUaaStore();
		const stopSpy = sandbox.spy(
			TokenManagement.getInstance(),
			"stopService"
		);

		const { rerender } = render(<UaaProvider store={storeA} />);
		await clock.tickAsync(1);

		// Swapping the store schedules a deferred teardown for store A while
		// store B becomes the active store.
		rerender(<UaaProvider store={storeB} />);
		await clock.tickAsync(5);

		// Store A's teardown must not stop the process-wide token service, since
		// it now belongs to the active store B.
		expect(stopSpy.called).to.be.false;
	});
});
