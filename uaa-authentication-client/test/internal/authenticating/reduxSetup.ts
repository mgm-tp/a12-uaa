// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { applyMiddleware, combineReducers, createStore, Store } from "redux";

import {
	UaaMiddlewares as uaaMiddlewares,
	UaaReducer
} from "../../../src/index.js";

/**
 *
 */
export function createUaaStore(): Store {
	return createStore(
		combineReducers({ uaa: UaaReducer }),
		applyMiddleware(...uaaMiddlewares())
	);
}

export default createUaaStore;
