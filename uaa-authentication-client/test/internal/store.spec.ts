// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import sinon, { SinonSandbox } from "sinon";
import { createSliceSelector } from "../../src/internal/utils/index.js";

describe("store", function () {
	let sandbox: SinonSandbox;
	let sliceName: string;
	const test = (slice: unknown): slice is unknown => true;
	const selector = (slice: unknown) => slice;

	beforeAll(function () {
		sandbox = sinon.createSandbox();
		sliceName = sinon.spy.name;
		sinon.spy();
		sinon.spy();
	});

	afterEach(function () {
		sandbox.restore();
	});

	it("createSliceSelector should correct", function () {
		const sliceSelector = createSliceSelector(sliceName, test, selector);
		expect(sliceSelector.length).toBe(1);
	});
});
