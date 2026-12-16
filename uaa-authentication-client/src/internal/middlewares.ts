// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { Middleware } from "redux";
import { SigninPopupArgs, SigninRedirectArgs } from "oidc-client-ts";

import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging";

import * as UaaActions from "./actions.js";
import { UAAServiceWorker } from "./serviceWorkerRegistration.js";
import { OidcClient } from "./factories/index.js";
import {
	AuthenticationType,
	isAuthenticationFailedPayload,
	SessionStorageKeys,
	UaaSagaDescriptor
} from "./interfaces/index.js";
import { uaaSaga } from "./sagas/uaaSaga.js";
import { TokenManagement } from "./tokenManagement.js";
import { reduxStore, sessionStorage } from "./utils/index.js";

/** @internal */
export function onUaaOidcMiddleware(): Middleware {
	return store => next => action => {
		const result = next(action);
		const {
			uaa: { authenticationType, user }
		} = store.getState();
		if (UaaActions.loggingInOIDC.match(action)) {
			OidcClient.userManager.signIn(
				action.payload as SigninPopupArgs | SigninRedirectArgs | undefined
			);
		} else if (UaaActions.oidc_silentRenewError.match(action)) {
			OidcClient.userManager.signOut();
		} else if (
			UaaActions.loggingOut.match(action) &&
			authenticationType === AuthenticationType.OAUTH2
		) {
			OidcClient.userManager.signOut();
		} else if (UaaActions.oidc_userFound.match(action)) {
			reduxStore.dispatch(
				UaaActions.updateAccessToken({
					access_token: user.access_token,
					authenticationType
				})
			);
		} else {
			return result;
		}

		return result;
	};
}

/** @internal */
export function onUaaCommonMiddleware(): Middleware {
	return store => next => action => {
		const result = next(action);
		if (!uaaSaga.task) {
			uaaSaga.init();
		}
		if (UaaActions.loggedOut.match(action)) {
			sessionStorage.removeItem(SessionStorageKeys.ACCESS_TOKEN);
			sessionStorage.removeItem(SessionStorageKeys.TOKEN_EXPIRATION_IN_SECONDS);
			sessionStorage.removeItem(SessionStorageKeys.TOKEN_EXPIRATION_TIMESTAMP);
			sessionStorage.removeItem(SessionStorageKeys.TOKEN_RENEW_TIMESTAMP);
			sessionStorage.removeItem(SessionStorageKeys.AUTHENTICATION_TYPE);
			sessionStorage.removeItem(SessionStorageKeys.SELF_CONFIGURE);
			TokenManagement.getInstance().stopService();
		} else if (UaaActions.loggedIn.match(action) && action.payload) {
			const { type, user } = action.payload;
			sessionStorage.setItem(SessionStorageKeys.AUTHENTICATION_TYPE, type);
			const access_token =
				action.payload?.access_token ||
				(user as { access_token?: string })?.access_token;
			UAAServiceWorker.postToken(access_token as string, type);
			if (access_token) {
				sessionStorage.setItem(SessionStorageKeys.ACCESS_TOKEN, access_token);
			}
			if (type !== AuthenticationType.OAUTH2) {
				TokenManagement.getInstance().startService();
			} else {
				store.dispatch(
					UaaActions.modifyingOidcUser(
						user as UaaActions.UserLoggedInPayload["user"] as never
					)
				);
			}
		} else if (UaaActions.updateAccessToken.match(action) && action.payload) {
			const { access_token, authenticationType } = action.payload;
			sessionStorage.setItem(SessionStorageKeys.ACCESS_TOKEN, access_token);
			UAAServiceWorker.postToken(
				access_token,
				authenticationType as AuthenticationType
			);
			if (authenticationType) {
				sessionStorage.setItem(
					SessionStorageKeys.AUTHENTICATION_TYPE,
					authenticationType
				);
			}
		} else if (UaaActions.restoreFailed.match(action) && action.payload) {
			const error = action.payload.error;
			if (error === undefined) {
				LoggerFactory.getLogger("UAA/Restore").error(
					"Timeout during restoration of the authentication state."
				);
			} else if (
				!isAuthenticationFailedPayload(error) ||
				error.status !== 403
			) {
				LoggerFactory.getLogger("UAA/Restore").error(
					"Error on restoring the authentication state",
					error
				);
			} else {
				LoggerFactory.getLogger("UAA/Restore").error(
					"Authentication state cannot be restored.",
					error
				);
			}
		}
		return result;
	};
}

/**
 *
 * @param overrideSagas
 */
export function UaaMiddlewares(
	overrideSagas?: UaaSagaDescriptor[]
): Middleware[] {
	uaaSaga.overrideSagas = overrideSagas ?? [];
	return [onUaaOidcMiddleware(), onUaaCommonMiddleware(), uaaSaga.middleware];
}

/**
 *
 */
export function createUaaOidcMiddlewares(): Middleware[] {
	return [onUaaOidcMiddleware(), onUaaCommonMiddleware(), uaaSaga.middleware];
}

/**
 *
 */
export function createUaaLocalMiddlewares(): Middleware[] {
	return [onUaaCommonMiddleware(), uaaSaga.middleware];
}

/**
 *
 */
export function createUaaSamlMiddlewares(): Middleware[] {
	return [onUaaCommonMiddleware(), uaaSaga.middleware];
}
