// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import sinon, { SinonSandbox } from "sinon";
import {
	createUaaOidcMiddlewares,
	onUaaOidcMiddleware
} from "../../src/internal/middlewares.js";

describe("middlewares", function () {
	let sandbox: SinonSandbox;

	beforeAll(function () {
		sandbox = sinon.createSandbox();
	});

	afterEach(function () {
		sandbox.restore();
	});

	it("createMiddlewares should return the correct middleware object", function () {
		const middleware = createUaaOidcMiddlewares();
		expect(typeof middleware).toBe("object");
		expect(middleware.length).toBe(3);
	});

	it("onUaaActionsMiddleware should return the correct middleware function", function () {
		const middleware = onUaaOidcMiddleware();
		expect(typeof middleware).toBe("function");
		expect(middleware.length).toBe(1);
	});
});
