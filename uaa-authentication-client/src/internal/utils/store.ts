// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { Store, UnknownAction } from "redux";

import { Action } from "@com.mgmtp.a12.client/typescript-fsa-redux-5-compat";

/**
 * @param sliceName
 * @param test
 * @param selector
 * @internal
 */
export function createSliceSelector<T, M>(
	sliceName: string,
	test: (slice: unknown) => slice is T,
	selector: (slice: T) => M
): (state: Record<string, unknown>) => M | undefined {
	return state => {
		if (state && sliceName in state) {
			const slice: unknown = state[sliceName];
			if (!test(slice)) {
				throw new Error(`State contains an invalid ${sliceName} slice.`);
			}

			return selector(slice);
		}
		throw new Error(`State does not contain a ${sliceName} slice.`);
	};
}

export type Selector<R> = (state: {}) => R;

export interface ConfigurableSelector<R> extends Selector<R> {
	withConfig: (params: { defaultValue: R }) => Selector<R>;
}

class ReduxStore {
	private store: Store | undefined;

	public setStore(store: Store): void {
		this.store = store;
	}

	public getStore(): Store<Record<string, unknown>, UnknownAction> | undefined {
		return this.store;
	}

	public dispatch(action: Action<unknown>): void {
		this.store?.dispatch(action);
	}
}

export const reduxStore = new ReduxStore();
export const sessionStorage = window.sessionStorage;
