// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
	RequestFilter,
	RequestFilterPayload,
	RequestFilterResult
} from "@com.mgmtp.a12.utils/utils-connector";

import { TokenConfiguration } from "../interfaces/index.js";

/**
 * Credentials filter is responsible for setting credentials
 */
export class CredentialsFilter implements RequestFilter {
	private tokenConfigure?: TokenConfiguration;

	constructor(tokenConfigure?: TokenConfiguration) {
		this.tokenConfigure = tokenConfigure;
	}

	canHandleRequest(requestInit: RequestFilterPayload): boolean {
		const extendedData = requestInit.payload.extendedData as {
			[key: string]: boolean;
		};
		if (extendedData?.unAuthorizeRequest) {
			return false;
		}
		return true;
	}

	doRequestFilter(
		requestFilterPayload: RequestFilterPayload
	): RequestFilterResult {
		if (!requestFilterPayload || !requestFilterPayload.request) {
			throw new Error("request init may not be falsy");
		}
		if (!requestFilterPayload.request.headers) {
			requestFilterPayload.request.headers = new Headers();
		}
		if (this.tokenConfigure?.allowCredentials) {
			requestFilterPayload.request.credentials = "include";
		}
		return {
			request: requestFilterPayload.request,
			continue: true
		};
	}
}
