// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
	ResponseFilter,
	ResponseFilterResult
} from "@com.mgmtp.a12.utils/utils-connector";

import * as UaaActions from "../actions.js";
import { SessionStorageKeys, TokenConfiguration } from "../interfaces/index.js";
import { reduxStore, sessionStorage } from "../utils/index.js";

/**
 * When you configure UAA with SAML protocol for trying failed request eg: getCurrentUser
 * you will receive a response header "Login" which give you login url.
 * This filter will handle this header and redirect you to login page of SAML server (IDP).
 */
export class TokenResponseFilter implements ResponseFilter {
	private tokenConfigure?: TokenConfiguration;

	constructor(tokenConfigure?: TokenConfiguration) {
		this.tokenConfigure = tokenConfigure;
	}

	doResponseFilter(response: Response | undefined): ResponseFilterResult {
		if (
			response === undefined ||
			response.headers.get(
				this.tokenConfigure?.generatedTokenHeaderName ?? "access_token"
			) === null
		) {
			return {
				response: response,
				continue: true
			};
		}
		const access_token = response.headers.get(
			this.tokenConfigure?.generatedTokenHeaderName ?? "access_token"
		);
		if (access_token) {
			const token_expiration_in_seconds = response.headers.get(
				"token_expiration_in_seconds"
			);
			const token_renew_in_seconds = response.headers.get(
				"token_renew_in_seconds"
			);
			sessionStorage.setItem(SessionStorageKeys.ACCESS_TOKEN, access_token);
			if (token_expiration_in_seconds) {
				sessionStorage.setItem(
					SessionStorageKeys.TOKEN_EXPIRATION_IN_SECONDS,
					token_expiration_in_seconds
				);
				const token_expiration_timestamp =
					Date.now() + Number(token_expiration_in_seconds) * 1000;
				sessionStorage.setItem(
					SessionStorageKeys.TOKEN_EXPIRATION_TIMESTAMP,
					token_expiration_timestamp.toString()
				);
			}
			if (token_renew_in_seconds) {
				const token_renew_timestamp =
					Date.now() + Number(token_renew_in_seconds) * 1000;
				sessionStorage.setItem(
					SessionStorageKeys.TOKEN_RENEW_TIMESTAMP,
					token_renew_timestamp.toString()
				);
			}
			reduxStore.dispatch(UaaActions.updateAccessToken({ access_token }));
		}
		return {} as ResponseFilterResult;
	}

	canHandleResponse(response: Response | undefined): boolean {
		if (!response || response.status === 401) {
			return false;
		}
		return true;
	}
}
