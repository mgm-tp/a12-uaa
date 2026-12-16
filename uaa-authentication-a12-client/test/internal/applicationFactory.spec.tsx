// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { applyMiddleware, createStore, type Store } from "redux";

import { ConnectorLocator } from "@com.mgmtp.a12.utils/utils-connector";
import {
	UaaActions,
	UaaMiddlewares
} from "@com.mgmtp.a12.uaa/uaa-authentication-client";
import type { UaaClientConfiguration } from "@com.mgmtp.a12.uaa/uaa-authentication-client";

import {
	withUaa,
	type UaaConfig,
	type ApplicationWithUaaConfig
} from "../../src/index.js";

const mockUaaConfig: UaaClientConfiguration = {
	serverURL: "http://localhost:8080"
};

const createBaseConfig = (): ApplicationWithUaaConfig => ({
	config: {},
	uaa: {
		configuration: mockUaaConfig
	}
});

describe("withUaa", function () {
	it("should mark uaa as configured", function () {
		const result = withUaa(createBaseConfig());

		expect(result.configured).toHaveProperty("uaa", true);
	});

	it("should add UAA reducer to config", function () {
		const result = withUaa(createBaseConfig());
		const cfg = result.config as Record<string, unknown>;

		expect(cfg).toHaveProperty("reducerMap");
		const reducerMap = cfg.reducerMap as Record<string, unknown>;
		expect(reducerMap).toHaveProperty("uaa");
		expect(reducerMap.uaa).toBeTypeOf("function");
	});

	it("should add UAA middlewares to config", function () {
		const result = withUaa(createBaseConfig());
		const cfg = result.config as Record<string, unknown>;

		expect(cfg).toHaveProperty("additionalMiddlewares");
		const middlewares = cfg.additionalMiddlewares as unknown[];
		expect(middlewares).toBeInstanceOf(Array);
		expect(middlewares.length).toBeGreaterThan(0);
	});

	it("should add busy triggers for login actions", function () {
		const result = withUaa(createBaseConfig());
		const cfg = result.config as Record<string, unknown>;
		const busyTrigger = cfg.applicationBusyTriggers as {
			start: unknown[];
			end: unknown[];
		};

		expect(busyTrigger.start).toContain(UaaActions.loggingInLocal);
		expect(busyTrigger.start).toContain(UaaActions.loggingInLDAP);
		expect(busyTrigger.start).toContain(UaaActions.loggingInOIDC);
		expect(busyTrigger.start).toContain(UaaActions.loggingInSAML);
		expect(busyTrigger.end).toContain(UaaActions.loggedIn);
		expect(busyTrigger.end).toContain(UaaActions.loginFailed);
	});

	it("should add reset triggers for logout actions", function () {
		const result = withUaa(createBaseConfig());
		const cfg = result.config as Record<string, unknown>;
		const resetTriggers = cfg.applicationResetTriggers as {
			resetRequested: unknown[];
			reset: unknown[];
		};

		expect(resetTriggers.resetRequested).toContain(UaaActions.logoutRequested);
		expect(resetTriggers.reset).toContain(UaaActions.loggedOut);
	});

	it("should preserve existing config properties", function () {
		const config = { ...createBaseConfig(), existingProperty: "test" };
		const result = withUaa(config);

		expect(result).toHaveProperty("existingProperty", "test");
	});

	it("should preserve uaa configuration in result", function () {
		const config = createBaseConfig();
		const result = withUaa(config);

		expect(result.uaa).toEqual(config.uaa);
	});

	it("should register an initial action that creates the server connector", async function () {
		// The server connector must exist once the application's initial actions
		// run, so features composed after withUaa (e.g.
		// withDataServicesConfiguration) can use it before the first render.
		const result = withUaa(createBaseConfig());

		expect(result).toHaveProperty("initialActions");
		expect(result.initialActions).toBeTypeOf("function");

		// Stub the self-configure request so no real network call is made, and
		// assert the connector is created regardless of any instance left behind
		// by earlier tests (ConnectorLocator is a global singleton).
		const fetchStub = vi
			.spyOn(globalThis, "fetch")
			.mockResolvedValue(new Response("{}", { status: 200 }));
		const createInstanceSpy = vi.spyOn(ConnectorLocator, "createInstance");

		try {
			const store: Store = createStore(
				() => ({}),
				applyMiddleware(...UaaMiddlewares())
			);
			await (result.initialActions as (s: Store) => Promise<void>)(store);

			expect(createInstanceSpy).toHaveBeenCalled();
			expect(ConnectorLocator.getInstance()).toBeDefined();
		} finally {
			createInstanceSpy.mockRestore();
			fetchStub.mockRestore();
		}
	});

	it("should work with override configurations", function () {
		const config: ApplicationWithUaaConfig = {
			config: {},
			uaa: {
				configuration: {
					serverURL: "http://localhost:8080",
					automaticallyLogin: true,
					overrideClientConfigures: {
						local: { serverURL: "http://localhost:9090" }
					}
				}
			}
		};

		const result = withUaa(config);

		expect(result.configured).toHaveProperty("uaa", true);
		expect(result.uaa!.configuration.automaticallyLogin).toBe(true);
	});
});

describe("UaaConfig type", function () {
	it("should require configuration with serverURL", function () {
		const config: UaaConfig = {
			configuration: { serverURL: "http://localhost:8080" }
		};

		expect(config.configuration.serverURL).toBeTypeOf("string");
	});

	it("should accept optional serverSelfConfigureUrl", function () {
		const config: UaaConfig = {
			configuration: {
				serverURL: "http://localhost:8080",
				serverSelfConfigureUrl: "http://localhost:8080/uaa/self-configuration"
			}
		};

		expect(config.configuration.serverSelfConfigureUrl).toBe(
			"http://localhost:8080/uaa/self-configuration"
		);
	});
});
