// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
	ResponseFilter,
	ResponseFilterResult
} from "@com.mgmtp.a12.utils/utils-connector";

import * as UaaAction from "../actions.js";
import { reduxStore } from "../utils/index.js";

import { NotAuthorizedError } from "./Errors.js";

/**
 * Filter which is in charge of handling 401 error.
 */
export class ResponseFilter401 implements ResponseFilter {
	canHandleResponse(response: Response | undefined): boolean {
		if (!response || response.status !== 401) {
			return false;
		}
		return true;
	}

	doResponseFilter(response: Response | undefined): ResponseFilterResult {
		if (response && !response.ok && response.status === 401) {
			if (reduxStore.getStore()) {
				reduxStore.dispatch(UaaAction.unauthorized({ url: response.url }));
			}
			return {
				response: response,
				continue: true,
				error: new NotAuthorizedError()
			};
		}
		return {
			response: response,
			continue: true
		};
	}
}
