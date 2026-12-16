// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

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
		const stopSpy = sandbox.spy(TokenManagement.getInstance(), "stopService");

		render(
			<StrictMode>
				<UaaProvider store={store} />
			</StrictMode>
		);
		// The StrictMode remount cancels the deferred teardown scheduled by the
		// intermediate unmount, so the token service keeps running.
		await clock.tickAsync(5);

		expect(stopSpy.called).to.equal(false);
	});

	it("tears down on a real unmount and sets up again on remount", async function () {
		const clock: SinonFakeTimers = sandbox.useFakeTimers();
		const store: Store = createUaaStore();
		const restoreSpy = sandbox.spy(
			LocalClient.getInstance(),
			"restoreAuthenticationState"
		);
		const stopSpy = sandbox.spy(TokenManagement.getInstance(), "stopService");

		const { unmount } = render(<UaaProvider store={store} />);
		await clock.tickAsync(1);
		expect(restoreSpy.callCount).to.equal(1);

		unmount();
		await clock.tickAsync(1);
		// A genuine unmount lets the deferred teardown fire.
		expect(stopSpy.calledOnce).to.equal(true);

		// The next mount for the same store sets everything up again.
		render(<UaaProvider store={store} />);
		await clock.tickAsync(1);
		expect(restoreSpy.callCount).to.equal(2);
	});

	it("keeps the new store's services alive on a store swap", async function () {
		const clock: SinonFakeTimers = sandbox.useFakeTimers();
		const storeA: Store = createUaaStore();
		const storeB: Store = createUaaStore();
		const stopSpy = sandbox.spy(TokenManagement.getInstance(), "stopService");

		const { rerender } = render(<UaaProvider store={storeA} />);
		await clock.tickAsync(1);

		// Swapping the store schedules a deferred teardown for store A while
		// store B becomes the active store.
		rerender(<UaaProvider store={storeB} />);
		await clock.tickAsync(5);

		// Store A's teardown must not stop the process-wide token service, since
		// it now belongs to the active store B.
		expect(stopSpy.called).to.equal(false);
	});
});
