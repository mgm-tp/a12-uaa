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
 * 1. Open-Source License – EUPL v1.2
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
 * THIS SOFTWARE IS PROVIDED “AS IS” AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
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
