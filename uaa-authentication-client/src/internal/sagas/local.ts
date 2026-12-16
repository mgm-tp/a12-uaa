// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { call, put, SagaGenerator } from "typed-redux-saga";
import type { Action as ReduxAction } from "redux";

import type { Action } from "@com.mgmtp.a12.client/typescript-fsa-redux-5-compat";

import * as UaaActions from "../actions.js";
import * as UaaRequest from "../utils/request.js";
import { AUTH_KEYS } from "../locale/index.js";
import { fetchServerRequest } from "../utils/index.js";
import {
	AuthenticationType,
	isUaaUser,
	UaaExtendedUser,
	UaaSagaDescriptor,
	UaaUser
} from "../interfaces/index.js";
import { UserLoginFailedPayload } from "../actions.js";

/**
 * Handles user authentication for both local and LDAP login
 * @param action - The login action containing user credentials
 */
function* userLoggingInSaga(
	action: Action<UaaActions.UserLoggingInPayload>
): SagaGenerator<void> {
	const { username, password, loginRelativeUrl } = action.payload;
	const type =
		action.type === UaaActions.loggingInLocal.type
			? AuthenticationType.LOCAL
			: AuthenticationType.ACTIVE_DIRECTORY_LDAP;

	try {
		const loginRequest = UaaRequest.buildLoginRequest(
			{ username, password },
			type,
			loginRelativeUrl
		);

		const response: Response = yield* call(fetchServerRequest, loginRequest);
		const data = yield* call(() => response.json());
		const user: UaaUser | UaaExtendedUser = validateUserResponse(data);
		yield* put(UaaActions.loggedIn({ user, type: type }));
		handlePostLoginRedirect(response);
	} catch (error) {
		const errorPayload = createErrorPayload(error);
		yield* put(UaaActions.loginFailed(errorPayload));
	}
}

function validateUserResponse(data: unknown): UaaUser | UaaExtendedUser {
	if (!isUaaUser(data)) {
		throw new Error("The server response cannot be interpreted!");
	}
	return data;
}

/**
 * Handles post-login redirect if a location header is present
 */
function handlePostLoginRedirect(response: Response): void {
	const redirectUrl = response.headers.get("Location");
	if (redirectUrl) {
		window.location.href = redirectUrl;
	}
}

/**
 * Creates an error payload from the caught error
 */
function createErrorPayload(error: unknown): UserLoginFailedPayload {
	const errorCode = AUTH_KEYS.auth.error.authenticationfailed;

	if (error instanceof Response) {
		return {
			errorCode,
			status: error.status,
			statusText: error.statusText
		};
	}

	if (error instanceof Error) {
		return {
			errorCode,
			statusText: error.message
		};
	}

	return {
		errorCode,
		statusText: "An unexpected error occurred"
	};
}

/**
 *
 */
const localClientSaga: UaaSagaDescriptor[] = [
	{
		canHandle: (action: ReduxAction) =>
			UaaActions.loggingInLocal.match(action) ||
			UaaActions.loggingInLDAP.match(action),
		handle: (action: Action<UaaActions.UserLoggingInPayload>) =>
			userLoggingInSaga(action)
	}
];

export default localClientSaga;
