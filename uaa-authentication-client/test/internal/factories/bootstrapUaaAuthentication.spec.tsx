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

		expect(ConnectorLocator.getInstance()).to.not.be.undefined;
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
