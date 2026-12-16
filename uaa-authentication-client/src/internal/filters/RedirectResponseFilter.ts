// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
	ResponseFilter,
	ResponseFilterResult
} from "@com.mgmtp.a12.utils/utils-connector";

/**
 * When you configure UAA with SAML protocol for trying failed request eg: getCurrentUser
 * you will receive a response header "Login" which give you login url.
 * This filter will handle this header and redirect you to login page of SAML server (IDP).
 */
export class RedirectResponseFilter implements ResponseFilter {
	doResponseFilter(response: Response | undefined): ResponseFilterResult {
		if (response === undefined || response.headers.get("Login") === null) {
			return {
				response: response,
				continue: true
			};
		}
		const loginUrl = response.headers.get("Login");
		window.location.replace(<string>loginUrl);
		return {} as ResponseFilterResult;
	}

	canHandleResponse(response: Response | undefined): boolean {
		if (!response || response.status === 200) {
			return false;
		}
		return true;
	}
}
