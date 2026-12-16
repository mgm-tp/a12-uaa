// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { call, put, SagaGenerator } from "typed-redux-saga";
import type { Action as ReduxAction } from "redux";

import type { Action } from "@com.mgmtp.a12.client/typescript-fsa-redux-5-compat";

import { UaaClient } from "../../index.js";

import * as UaaActions from "../actions.js";
import {
	AuthenticationType,
	isUaaUser,
	UaaExtendedUser,
	UaaSagaDescriptor,
	UaaUser
} from "../interfaces/index.js";
import * as UaaRequest from "../utils/request.js";
import { dispatchAndCheckServerRequest } from "../utils/index.js";
import { AUTH_KEYS } from "../locale/index.js";
import { uaaClient } from "../factories/index.js";

/**
 *
 */
function getUser(): Promise<UaaUser | UaaExtendedUser> {
	const getUserDataRequest = UaaRequest.buildGetUserRequest();
	return dispatchAndCheckServerRequest<UaaUser | UaaExtendedUser>(
		getUserDataRequest,
		isUaaUser
	);
}

/**
 * @param action
 */
function* restoreSuccessSaga(
	action: Action<UaaActions.RestorePayload>
): SagaGenerator<void> {
	if (action.payload.authenticationType === AuthenticationType.SAML) {
		try {
			const user: UaaUser | UaaExtendedUser = yield* call(getUser);
			yield* put(UaaActions.loggedIn({ user, type: AuthenticationType.SAML }));
		} catch (error) {
			const { status, statusText } = error as Response;
			const errorCode = AUTH_KEYS.auth.error.authenticationfailed;
			yield* put(UaaActions.loginFailed({ errorCode, status, statusText }));
		}
	}
}

/**
 * @param action
 */
function* userLoggingInSaga(): SagaGenerator<void> {
	try {
		const { loginRelativeUrl } = uaaClient.getSamlConfiguration();
		const baseUrl =
			UaaClient.getClientConfiguration(AuthenticationType.SAML)?.serverURL ||
			"";
		let loginUrl = `${baseUrl}${loginRelativeUrl}`;
		if (baseUrl && baseUrl.slice(-1) !== "/") {
			loginUrl = `${baseUrl}/${loginRelativeUrl}`;
		}
		if (loginRelativeUrl) {
			window.location.href = loginUrl;
		} else {
			const user: UaaUser | UaaExtendedUser = yield* call(getUser);
			yield* put(UaaActions.loggedIn({ user, type: AuthenticationType.SAML }));
		}
	} catch (error) {
		const { status, statusText } = error as Response;
		const errorCode = AUTH_KEYS.auth.error.authenticationfailed;
		yield* put(UaaActions.loginFailed({ errorCode, status, statusText }));
	}
}

/**
 *
 */

const samlClientSaga: UaaSagaDescriptor[] = [
	{
		canHandle: (action: ReduxAction) => UaaActions.loggingInSAML.match(action),
		handle: () => userLoggingInSaga()
	},
	{
		canHandle: (action: ReduxAction) => UaaActions.restoreSuccess.match(action),
		handle: (action: Action<UaaActions.RestorePayload>) =>
			restoreSuccessSaga(action)
	}
];
export default samlClientSaga;
