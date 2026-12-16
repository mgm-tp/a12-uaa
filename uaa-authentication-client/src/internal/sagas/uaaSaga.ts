// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { SagaGenerator, takeEvery } from "typed-redux-saga";
import createSagaMiddleware, { Task } from "redux-saga";

import type { Action } from "@com.mgmtp.a12.client/typescript-fsa-redux-5-compat";

import { UaaSagaDescriptor } from "../interfaces/index.js";

import localSaga from "./local.js";
import samlSaga from "./saml.js";
import commonSaga from "./common.js";
import oidcSaga from "./oidc.js";

/** @internal */
export class UaaSaga {
	private _task: Task | undefined;
	private _overrideSagas: UaaSagaDescriptor[] = [];

	public get overrideSagas(): UaaSagaDescriptor[] {
		return this._overrideSagas;
	}

	public set overrideSagas(value: UaaSagaDescriptor[]) {
		this._overrideSagas = value;
	}

	// @ts-expect-error FIXME ESM issue
	private _middleware = createSagaMiddleware();

	private rootSaga: UaaSagaDescriptor[] = [
		...commonSaga,
		...samlSaga,
		...localSaga,
		...oidcSaga
	];

	public get middleware() {
		return this._middleware;
	}

	public set middleware(value) {
		this._middleware = value;
	}

	public get task(): Task | undefined {
		return this._task;
	}

	public set task(value: Task | undefined) {
		this._task = value;
	}

	public init() {
		if (this.task) {
			this.task.cancel();
		}
		this.task = this.middleware.run(watchDispatchSaga, [
			...this.overrideSagas,
			...this.rootSaga
		]);
	}
}

/**
 *
 * @param sagas
 */
function* watchDispatchSaga(sagas: UaaSagaDescriptor[]): SagaGenerator<void> {
	yield* takeEvery(() => true, dispatch, sagas);
}

/**
 *
 * @param sagas
 * @param action
 */
function* dispatch(sagas: UaaSagaDescriptor[], action: Action<void>) {
	const firstMatchingSaga = sagas.find(saga => saga.canHandle(action));
	if (firstMatchingSaga) {
		yield firstMatchingSaga.handle(action);
	}
}

/** @internal */
export const uaaSaga = new UaaSaga();
