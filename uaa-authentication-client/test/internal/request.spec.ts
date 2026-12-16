// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import fetchMock from "fetch-mock";

import {
	isUaaUser,
	UaaExtendedUser,
	UaaUser
} from "../../src/internal/interfaces/user.js";
import { AuthenticationType, UaaClient } from "../../src/index.js";
import { dispatchAndCheckServerRequest } from "../../src/internal/utils/dispatchServerRequest.js";
import { buildLoginRequest } from "../../src/internal/utils/index.js";

describe("Normalize all URLs within connector", function () {
	beforeEach(function () {
		fetchMock.reset();
	});

	afterEach(function () {
		fetchMock.reset();
	});

	it("serverURL have backslash at the end", function () {
		return new Promise<void>(resolve => {
			fetchMock.postOnce((url: string) => {
				if (url === "/uaaServer/user/local/login") {
					resolve();
				}
				return true;
			}, {});

			UaaClient.init({
				serverURL: "uaaServer/"
			});
			const loginRequest = buildLoginRequest(
				{ username: "admin", password: "admin" },
				AuthenticationType.LOCAL
			);
			dispatchAndCheckServerRequest<UaaUser | UaaExtendedUser>(
				loginRequest,
				isUaaUser
			).catch(() => {
				/* Expected: mock response fails isUaaUser check */
			});
		});
	});

	it("serverURL haven't backslash at the end", function () {
		return new Promise<void>(resolve => {
			fetchMock.postOnce((url: string) => {
				if (url === "/uaaServer/user/local/login") {
					resolve();
				}
				return true;
			}, {});

			UaaClient.init({
				serverURL: "uaaServer"
			});
			const loginRequest = buildLoginRequest(
				{ username: "admin", password: "admin" },
				AuthenticationType.LOCAL
			);
			dispatchAndCheckServerRequest<UaaUser | UaaExtendedUser>(
				loginRequest,
				isUaaUser
			).catch(() => {
				/* Expected: mock response fails isUaaUser check */
			});
		});
	});
});
