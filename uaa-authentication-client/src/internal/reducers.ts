// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { AnyAction } from "redux";

import {
	isUaaModifiedOidcUser,
	UaaOidcModifiedUser,
	UaaOidcUser
} from "../index.js";

import * as UaaActions from "./actions.js";
import { AuthenticationState, AuthenticationType } from "./interfaces/index.js";
import { UaaLoggedInSlice, UaaSlice } from "./selectors.js";

/**
 * Reduces the authentication related actions
 * @param slice
 * @param action
 */
// eslint-disable-next-line complexity
export function AuthenticationReducer(
	slice: UaaSlice = {
		state: AuthenticationState.NOT_AUTHENTICATED,
		authenticationType: undefined
	},
	action: AnyAction
): UaaSlice {
	const newSlice = slice;
	const removeError = function (slide: Record<string, unknown>) {
		const { error, ...restSlide } = slide;
		return restSlide;
	};

	switch (action.type) {
		case UaaActions.loggingInOIDC.type:
			return {
				...removeError(newSlice),
				state: AuthenticationState.AUTHENTICATING,
				authenticationType: AuthenticationType.OAUTH2
			};
		case UaaActions.loggingInSAML.type:
			return {
				...removeError(newSlice),
				state: AuthenticationState.AUTHENTICATING,
				authenticationType: AuthenticationType.SAML
			};
		case UaaActions.loggingInLocal.type:
			return {
				...removeError(newSlice),
				state: AuthenticationState.AUTHENTICATING,
				authenticationType: AuthenticationType.LOCAL
			};
		case UaaActions.loggingInLDAP.type:
			return {
				...removeError(newSlice),
				state: AuthenticationState.AUTHENTICATING,
				authenticationType: AuthenticationType.ACTIVE_DIRECTORY_LDAP
			};
		case UaaActions.loggedIn.type:
			if (
				slice.state !== AuthenticationState.AUTHENTICATED ||
				slice.user !== action.payload.user
			) {
				const { user, type } = action.payload;
				return {
					...removeError(newSlice),
					state: AuthenticationState.AUTHENTICATED,
					user,
					authenticationType: type
				};
			}
			return newSlice;
		case UaaActions.loginFailed.type:
			if (
				slice.state !== AuthenticationState.NOT_AUTHENTICATED ||
				slice.error !== action.payload.errorCode
			) {
				return {
					authenticationType: newSlice.authenticationType,
					state: AuthenticationState.NOT_AUTHENTICATED,
					error: action.payload.errorCode
				};
			}
			return newSlice;
		case UaaActions.oidc_session_terminated.type:
		case UaaActions.oidc_user_signed_out.type:
		case UaaActions.oidc_user_expired.type:
		case UaaActions.oidc_silentRenewError.type:
			if (slice.state !== AuthenticationState.NOT_AUTHENTICATED) {
				return {
					state: AuthenticationState.NOT_AUTHENTICATED
				};
			}
			return newSlice;
		case UaaActions.loggedOut.type:
			if (
				slice.state !== AuthenticationState.NOT_AUTHENTICATED &&
				!(action.payload as UaaActions.UserLoggedOutPayload | undefined)
					?.pendingRedirect
			) {
				return {
					state: AuthenticationState.NOT_AUTHENTICATED
				};
			}
			return newSlice;
		case UaaActions.oidc_userFound.type: {
			const userPayload = action.payload as UaaOidcUser;
			const oldUser = (newSlice as UaaLoggedInSlice)?.user;
			const newUser = isUaaModifiedOidcUser(oldUser)
				? new UaaOidcModifiedUser(
						userPayload,
						oldUser.roles,
						oldUser.additionalProperties
					)
				: userPayload;
			return {
				...newSlice,
				authenticationType: AuthenticationType.OAUTH2,
				state: AuthenticationState.AUTHENTICATED,
				user: newUser
			};
		}
		case UaaActions.modifiedOidcUser.type:
			if (
				slice.state !== AuthenticationState.NOT_AUTHENTICATED ||
				slice.error !== action.payload.errorCode
			) {
				const user = action.payload;
				return {
					...removeError(newSlice),
					state: AuthenticationState.AUTHENTICATED,
					user,
					authenticationType: AuthenticationType.OAUTH2
				};
			}
			return newSlice;
		case UaaActions.updateAccessToken.type:
			return {
				...removeError(newSlice),
				authenticationType:
					action.payload.authenticationType || newSlice.authenticationType,
				state: AuthenticationState.AUTHENTICATED,
				user: (newSlice as UaaLoggedInSlice)?.user,
				access_token: action.payload.access_token
			};
		case UaaActions.updateUserInfo.type:
			return {
				...removeError(newSlice),
				authenticationType: (newSlice as UaaLoggedInSlice)?.authenticationType,
				state: AuthenticationState.AUTHENTICATED,
				user: action.payload,
				access_token: (newSlice as UaaLoggedInSlice)?.access_token
			};
		default:
			return newSlice;
	}
}
