// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
	loggingInLocal,
	loggingOut,
	modifiedOidcUser,
	modifyingOidcUser,
	modifyOidcUserFailed
} from "../../src/internal/actions.js";

describe("actions", function () {
	it("loggingInLocal should return the correct action object", function () {
		const result = loggingInLocal;
		const expectedAction = {
			type: "UAA/LOCAL/LOGGING_IN"
		};
		expect(result.type).toBe(expectedAction.type);
		expect(result.toString()).toBe(expectedAction.type);
	});

	it("logout should return the correct action object", function () {
		const result = loggingOut;
		const expectedAction = {
			type: "UAA/LOGGING_OUT"
		};
		expect(result.type).toBe(expectedAction.type);
		expect(result.toString()).toBe(expectedAction.type);
	});

	it("modifying user should return the correct action object", function () {
		const result = modifyingOidcUser;
		const expectedAction = {
			type: "UAA/MODIFYING_OIDC_USER"
		};
		expect(result.type).toBe(expectedAction.type);
		expect(result.toString()).toBe(expectedAction.type);
	});

	it("modified user should return the correct action object", function () {
		const result = modifiedOidcUser;
		const expectedAction = {
			type: "UAA/MODIFIED_OIDC_USER"
		};
		expect(result.type).toBe(expectedAction.type);
		expect(result.toString()).toBe(expectedAction.type);
	});

	it("modified user failed should return the correct action object", function () {
		const result = modifyOidcUserFailed;
		const expectedAction = {
			type: "UAA/MODIFY_OIDC_USER_FAILED"
		};
		expect(result.type).toBe(expectedAction.type);
		expect(result.toString()).toBe(expectedAction.type);
	});
});
