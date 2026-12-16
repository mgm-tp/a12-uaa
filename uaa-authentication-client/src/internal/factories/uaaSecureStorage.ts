// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { reduxStore, sessionStorage } from "../utils/index.js";
import * as UaaActions from "../actions.js";

interface SessionStorageMap {
	[key: string]: string | undefined;
}

export class UaaSecureStorage {
	private static _instance: UaaSecureStorage;

	static createInstance(): void {
		this._instance = new UaaSecureStorage();
	}

	static getInstance(): UaaSecureStorage {
		if (!this._instance) {
			this._instance = new UaaSecureStorage();
		}
		return this._instance;
	}

	public initShareSecuredData(
		keys: string[],
		isSharingAllowed: () => boolean = () => true
	) {
		window.addEventListener("storage", (event: StorageEvent) => {
			if (!event.newValue) {
				return;
			}
			if (event.key === "requestSharedDataEvent") {
				reduxStore.dispatch(UaaActions.sessionStorageSharingData());
				const data: SessionStorageMap = {};
				for (const key in sessionStorage) {
					// eslint-disable-next-line no-prototype-builtins
					if (sessionStorage.hasOwnProperty(key) && keys?.includes(key)) {
						data[key] = sessionStorage.getItem(key) as string;
					}
				}
				// concat data from session storage and share in response
				const sharedDataPayload: string = JSON.stringify(data);
				localStorage.setItem("responseSharedDataEvent", sharedDataPayload);
				localStorage.removeItem("responseSharedDataEvent");
			} else if (event.key === "responseSharedDataEvent") {
				const data = JSON.parse(event.newValue);
				for (const key in data) {
					if (
						// eslint-disable-next-line no-prototype-builtins
						data.hasOwnProperty(key) &&
						keys?.includes(key) &&
						!sessionStorage.getItem(key)
					) {
						sessionStorage.setItem(key, data[key]);
					}
				}
				reduxStore.dispatch(UaaActions.sessionStorageSharedData());
			}
		});
		if (isSharingAllowed()) {
			localStorage.setItem(
				"requestSharedDataEvent",
				"Event triggers share data securely using local storage"
			);
			localStorage.removeItem("requestSharedDataEvent");
		}
	}
}
