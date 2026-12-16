// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { expect } from "chai";
import fetchMock from "fetch-mock";
import { render, cleanup } from "@testing-library/react";
import { Unsubscribe } from "redux";

import { UaaClient } from "../../../../src/index.js";
import { UaaProvider } from "../../../../src/index.js";
import { sessionStorage } from "../../../../src/internal/utils/index.js";
import selfConfigure from "../../resources/self-configuration.json" with { type: "json" };

import createUaaStore from "../reduxSetup.js";

const unsubscribe: Unsubscribe = () => undefined;
let store = createUaaStore();

describe("SelfConfigure test", function () {
	beforeEach(function () {
		store = createUaaStore();
		render(<UaaProvider store={store} />);
	});

	afterEach(function () {
		// cleanup on exiting
		fetchMock.reset();
		cleanup();
		unsubscribe();
	});

	it("Initial UaaClient", async function () {
		fetchMock.get(
			"uaa/uaa-authentication/selfconfigure",
			JSON.stringify(selfConfigure)
		);
		await UaaClient.init({
			serverURL: "/uaa/"
		});
		const stored = sessionStorage.getItem("selfConfigure");
		expect(JSON.parse(stored!)).to.deep.include({
			applicationBaseUrl: "http://localhost:8080",
			uaaBaseUrl: "http://localhost:8080"
		});
	});
});
