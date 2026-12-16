// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { expect } from "chai";

import * as UaaActions from "../../src/internal/actions.js";
import {
	AuthenticationState,
	AuthenticationType
} from "../../src/internal/interfaces/index.js";
import { AuthenticationReducer } from "../../src/internal/reducers.js";
import { UaaSlice } from "../../src/internal/selectors.js";

import { uaaUserMock, accessTokenMock } from "./authenticating/mockState.js";

const authenticatedSamlSlice = {
	state: AuthenticationState.AUTHENTICATED,
	authenticationType: AuthenticationType.SAML,
	user: uaaUserMock,
	access_token: accessTokenMock
} as unknown as UaaSlice;

describe("AuthenticationReducer", function () {
	describe("loggedOut", function () {
		it("resets the state for SAML without a pending redirect", function () {
			const result = AuthenticationReducer(
				authenticatedSamlSlice,
				UaaActions.loggedOut()
			);
			expect(result).to.deep.equal({
				state: AuthenticationState.NOT_AUTHENTICATED
			});
		});

		it("keeps the state while a logout redirect is pending", function () {
			const result = AuthenticationReducer(
				authenticatedSamlSlice,
				UaaActions.loggedOut({ pendingRedirect: true })
			);
			expect(result).to.deep.equal(authenticatedSamlSlice);
		});

		it("resets the state for the other authentication types", function () {
			const result = AuthenticationReducer(
				{
					...authenticatedSamlSlice,
					authenticationType: AuthenticationType.LOCAL
				} as unknown as UaaSlice,
				UaaActions.loggedOut()
			);
			expect(result).to.deep.equal({
				state: AuthenticationState.NOT_AUTHENTICATED
			});
		});
	});

	describe("oidc_silentRenewError", function () {
		it("resets the state", function () {
			const result = AuthenticationReducer(
				{
					...authenticatedSamlSlice,
					authenticationType: AuthenticationType.OAUTH2
				} as unknown as UaaSlice,
				UaaActions.oidc_silentRenewError({ error: new Error("failed") })
			);
			expect(result).to.deep.equal({
				state: AuthenticationState.NOT_AUTHENTICATED
			});
		});
	});
});
