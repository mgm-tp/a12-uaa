// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import type { Action as ReduxAction } from "redux";
import { SagaGenerator } from "typed-redux-saga";

/* eslint-disable no-unused-vars */
export enum AuthenticationState {
	AUTHENTICATING = "authenticating",
	AUTHENTICATED = "authenticated",
	NOT_AUTHENTICATED = "not_authenticate"
}

export enum AuthenticationType {
	LOCAL = "LOCAL",
	SAML = "SAML",
	OAUTH2 = "OAUTH2",
	ACTIVE_DIRECTORY_LDAP = "ACTIVE_DIRECTORY_LDAP"
}

export interface AuthenticationFailedPayload {
	readonly timestamp: string;
	readonly status: number;
	readonly error: string;
	readonly message: string;
	readonly path: string;
}

/**
 * @param obj
 */
export function isAuthenticationFailedPayload(
	obj: unknown
): obj is AuthenticationFailedPayload {
	if (typeof obj === "object" && obj) {
		return (
			obj &&
			"timestamp" in obj &&
			"error" in obj &&
			"status" in obj &&
			"message" in obj &&
			"path" in obj &&
			typeof obj.timestamp === "string" &&
			typeof obj.error === "string" &&
			typeof obj.status === "number" &&
			typeof obj.message === "string" &&
			typeof obj.path === "string"
		);
	}
	return false;
}

export interface Token {
	readonly token: string;
}

/**
 * @param obj
 */
export function isToken(obj: Token | Record<string, unknown>): obj is Token {
	return obj && "token" in obj && typeof obj.token === "string";
}

export type UaaSagaDescriptor = {
	canHandle(action: ReduxAction): boolean;
	handle(action: ReduxAction): SagaGenerator<void>;
};

export enum SessionStorageKeys {
	TOKEN_EXPIRATION_IN_SECONDS = "token_expiration_in_seconds",
	TOKEN_EXPIRATION_TIMESTAMP = "token_expiration_timestamp",
	ACCESS_TOKEN = "access_token",
	TOKEN_RENEW_TIMESTAMP = "token_renew_timestamp",
	AUTHENTICATION_TYPE = "authenticationType",
	SELF_CONFIGURE = "selfConfigure"
}
