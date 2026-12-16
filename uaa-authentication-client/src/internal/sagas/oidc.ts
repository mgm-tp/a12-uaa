// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { call, put, SagaGenerator } from "typed-redux-saga";
import type { Action as ReduxAction } from "redux";

import type { Action } from "@com.mgmtp.a12.client/typescript-fsa-redux-5-compat";
import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging";

import * as UaaActions from "../actions.js";
import {
	isUaaUser,
	Role,
	UaaOidcModifiedUser,
	UaaOidcUser,
	UaaSagaDescriptor,
	UaaUser
} from "../interfaces/index.js";
import * as UaaRequest from "../utils/request.js";
import { dispatchAndCheckServerRequest } from "../utils/index.js";

const logger = LoggerFactory.getLogger("UAA/OIDC");

/**
 *
 */
function getCurrentUser(currentUserUrl?: string): Promise<UaaUser> {
	const getUserDataRequest = UaaRequest.buildGetUserRequest(currentUserUrl);
	return dispatchAndCheckServerRequest<UaaUser>(getUserDataRequest, isUaaUser);
}

/**
 *
 * @param user
 */
function hasRoles(user: UaaUser): user is UaaUser & { roles: Role[] } {
	return "roles" in user;
}

/**
 *
 * @param user
 */
function hasAdditionalProperties(
	user: UaaUser
): user is UaaUser & { additionalProperties: Record<string, unknown> } {
	return "additionalProperties" in user;
}

/**
 * @param action
 */
function* modifyUser(action: Action<UaaOidcUser>): SagaGenerator<void> {
	const user = action.payload as UaaOidcUser;

	try {
		if (user.currentUserUrl && !URL.canParse(user.currentUserUrl)) {
			logger.error(`Invalid URL of currentUserURL: ${user.currentUserUrl}`);
			throw {
				status: 400,
				statusText: "Invalid URL of currentUserURL"
			};
		}
		const currentUser = yield* call(getCurrentUser, user.currentUserUrl);
		const uaaOidcModifiedUser: UaaOidcModifiedUser = new UaaOidcModifiedUser(
			user,
			hasRoles(currentUser) ? currentUser.roles : undefined,
			hasAdditionalProperties(currentUser)
				? currentUser.additionalProperties
				: undefined
		);
		yield* put(UaaActions.modifiedOidcUser(uaaOidcModifiedUser));
	} catch (error) {
		const { status, statusText } = error as Response;
		yield* put(
			UaaActions.modifyOidcUserFailed({
				status: status,
				statusText: statusText
			})
		);
	}
}

const oidcClientSaga: UaaSagaDescriptor[] = [
	{
		canHandle: (action: ReduxAction) =>
			UaaActions.modifyingOidcUser.match(action),
		handle: (action: Action<UaaOidcUser>) => modifyUser(action)
	}
];
export default oidcClientSaga;
