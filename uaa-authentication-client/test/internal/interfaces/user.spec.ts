// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import * as Assert from "node:assert";

import {
	isUaaExtendedUser,
	isUaaOidcUser,
	isUaaUser,
	isUaaModifiedOidcUser
} from "../../../src/index.js";

import {
	uaaExtendedUserMock,
	userModifiedUserMock
} from "../authenticating/mockState.js";

describe("user interface", function () {
	it("isUaaUser return true which correct type", function () {
		const uaaUser = {
			username: "username",
			displayName: "displayName"
		};
		Assert.strictEqual(isUaaUser(uaaUser), true);
	});

	it("isUaaUser return false which incorrect type", function () {
		const notUaaUser = "not UAA user";
		Assert.strictEqual(isUaaUser(notUaaUser), false);
	});

	it("isUaaExtendedUser return true which correct type", function () {
		Assert.strictEqual(isUaaExtendedUser(uaaExtendedUserMock), true);
	});

	it("isUaaExtendedUser return false which incorrect type", function () {
		const uaaUser = {
			username: "username",
			displayName: "displayName",
			lastName: "last name",
			email: "email"
		};
		Assert.strictEqual(isUaaExtendedUser(uaaUser), false);
	});

	it("isUaaOidcUser return true which correct type", function () {
		const uaaUser = {
			access_token: "access token",
			id_token: "id token",
			token_type: "token type"
		};
		Assert.strictEqual(isUaaOidcUser(uaaUser), true);
	});

	it("isUaaOidcUser return false which incorrect type", function () {
		const uaaUser = {
			access_token: "access token",
			token_type: "token type"
		};
		Assert.strictEqual(isUaaOidcUser(uaaUser), false);
	});

	it("isUaaModifiedOidcUser return false which incorrect type", function () {
		const uaaUser = {
			id_token: "id token",
			access_token: "access token",
			token_type: "token type"
		};
		Assert.strictEqual(isUaaModifiedOidcUser(uaaUser), false);
	});

	it("isUaaModifiedOidcUser return true which correct type", function () {
		Assert.strictEqual(isUaaModifiedOidcUser(userModifiedUserMock), true);
	});
});
