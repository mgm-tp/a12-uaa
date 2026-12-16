// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import "isomorphic-fetch";
import { expect } from "chai";
import fetchMock from "fetch-mock";
import sinon, { SinonSandbox } from "sinon";
import { Store } from "redux";

import { ConnectorLocator } from "@com.mgmtp.a12.utils/utils-connector";

import {
	UaaClient,
	bootstrapUaaAuthentication,
	type UaaClientConfiguration
} from "../../../src/index.js";
import { sessionStorage } from "../../../src/internal/utils/index.js";

import createUaaStore from "../authenticating/reduxSetup.js";

// A plain (non-offline) configuration so that UaaClient.init takes the
// self-configure path, which creates the server connector via ConnectorLocator.
const uaaClientConfiguration: UaaClientConfiguration = {
	serverURL: "http://localhost:8080"
};

describe("bootstrapUaaAuthentication", function () {
	let sandbox: SinonSandbox;

	beforeEach(function () {
		sandbox = sinon.createSandbox();
		// Self-configure request is irrelevant here: any response leaves the
		// server connector created (ConnectorLocator), which is what we assert.
		fetchMock.mock("*", 500);
	});

	afterEach(function () {
		sandbox.restore();
		fetchMock.restore();
		sessionStorage.clear();
	});

	it("creates the server connector (A12-18885)", async function () {
		const store: Store = createUaaStore();

		await bootstrapUaaAuthentication(store, uaaClientConfiguration);

		expect(ConnectorLocator.getInstance()).to.not.equal(undefined);
	});

	it("runs the one-time init only once per store (A12-17519)", async function () {
		const store: Store = createUaaStore();
		const initSpy = sandbox.spy(UaaClient, "init");

		await bootstrapUaaAuthentication(store, uaaClientConfiguration);
		await bootstrapUaaAuthentication(store, uaaClientConfiguration);

		// Second call for the same store is a no-op: no duplicate backend
		// request / UAA/LOGGED_IN dispatch under React.StrictMode double-mount.
		expect(initSpy.callCount).to.equal(1);
	});

	it("runs the init again for a different store", async function () {
		const initSpy = sandbox.spy(UaaClient, "init");

		await bootstrapUaaAuthentication(createUaaStore(), uaaClientConfiguration);
		await bootstrapUaaAuthentication(createUaaStore(), uaaClientConfiguration);

		expect(initSpy.callCount).to.equal(2);
	});

	it("resolves and retries when init fails", async function () {
		const store: Store = createUaaStore();
		const initStub = sandbox
			.stub(UaaClient, "init")
			.onFirstCall()
			.rejects(new Error("boom"))
			.onSecondCall()
			.resolves();

		// A failed bootstrap resolves (so the application still renders)...
		await bootstrapUaaAuthentication(store, uaaClientConfiguration);
		// ...and its entry is cleared, so a later mount retries the init.
		await bootstrapUaaAuthentication(store, uaaClientConfiguration);

		expect(initStub.callCount).to.equal(2);
	});
});
