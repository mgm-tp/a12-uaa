// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
	AnyAction,
	applyMiddleware,
	combineReducers,
	createStore,
	type Store
} from "redux";
import { putResolve } from "typed-redux-saga";
import {
	UaaActions,
	UaaMiddlewares,
	UaaReducer,
	UaaSagaDescriptor
} from "@com.mgmtp.a12.uaa/uaa-authentication-client";
import { Localization } from "../common/localization/localization.js";
import { getComposeWithDevTools } from "../common/redux.js";

function logoutIDP(): UaaSagaDescriptor {
	return {
		canHandle(action: AnyAction) {
			return UaaActions.logoutRequested.match(action);
		},
		*handle() {
			yield* putResolve(UaaActions.loggingOut());
		}
	};
}

const createRootReducer = () =>
	combineReducers({
		appReducer: Localization.localeReducer,
		uaa: UaaReducer
	});

export const store: Store = createStore(
	createRootReducer(),
	getComposeWithDevTools()(applyMiddleware(...UaaMiddlewares([logoutIDP()])))
);
