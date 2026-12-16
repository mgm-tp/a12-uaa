// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import * as Assert from "node:assert";
import * as FileSystem from "node:fs";

import { isToken, isUaaUser, Token, UaaUser } from "../../../src/index.js";

describe("com.mgmtp.a12.uaa.authentication", function () {
	it("UserData::OK", function () {
		const loginResponse = FileSystem.readFileSync(
			"test/internal/resources/login_response.json",
			{ encoding: "utf8" }
		);
		const user: UaaUser = JSON.parse(loginResponse);
		if (user !== null && isUaaUser(user)) {
			Assert.strictEqual(user.username, "admin", "");
			Assert.strictEqual(user.displayName, "Administrator");
		} else {
			Assert.fail("Typeguard is not working");
		}
	});

	it("Token::OK", function () {
		const token = FileSystem.readFileSync(
			"test/internal/resources/token.json",
			{ encoding: "utf8" }
		);
		const tokenResult: Token = JSON.parse(token);
		if (tokenResult !== null && isToken(tokenResult)) {
			Assert.strictEqual(tokenResult.token, "abcdef", "Token is not equal");
		} else {
			Assert.fail("Typeguard is not working");
		}
	});
});
