// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { IDP_ACTION_STATUS, IdpActionStatus } from "../constants.js";
import { IdpActionResult } from "../types.js";

// the names Keycloak appends to the login callback of an application-initiated action
const ACTION_PARAM = "kc_action";
const STATUS_PARAM = "kc_action_status";

// the result waits here between the login callback and the profile, so it never travels in the app's own URL
const STORAGE_KEY = "uaa-profile.idpActionResult";
// a result the profile did not take soon after the return belongs to no page any more
const MAX_AGE_MS = 5 * 60 * 1000;

const STATUSES: readonly string[] = Object.values(IDP_ACTION_STATUS);

function isStatus(value: unknown): value is IdpActionStatus {
	return typeof value === "string" && STATUSES.includes(value);
}

interface StoredResult extends IdpActionResult {
	/** When the login callback stored it, in ms since the epoch. */
	readonly at: number;
}

function storeResult(result: IdpActionResult): void {
	const stored: StoredResult = { ...result, at: Date.now() };
	try {
		sessionStorage.setItem(STORAGE_KEY, JSON.stringify(stored));
	} catch {
		// no storage, e.g. blocked by the browser: the profile shows no result
	}
}

/**
 * Where the app's login callback goes after an IDP action that the `keycloak` provider started, e.g. `UPDATE_PASSWORD`:
 * the `returnUrl` of the login state. The result of the action is taken from the callback URL and kept in the session
 * storage for the profile to report, so the URL is the page as it was, without Keycloak's parameters. Only a page of
 * the app's own origin, as path, query and hash, ready for the router; `undefined` when the state has none, i.e. after
 * an ordinary login.
 *
 * ```ts
 * const user = await UaaClient.getOidcClient().processLoginCallback();
 * navigate(idpActionReturnUrl(user.state) ?? "/", { replace: true });
 * ```
 *
 * @param state - the `state` of the user the login callback returns
 * @param callbackUrl - the URL of the login callback, defaults to the current page; pass the URL read before
 *     `processLoginCallback` when something may change the address in between, e.g. a router started by `loggedIn`
 */
export function idpActionReturnUrl(
	state: unknown,
	callbackUrl: string = window.location.href
): string | undefined {
	const { returnUrl, idpAction } = (state ?? {}) as {
		readonly returnUrl?: unknown;
		readonly idpAction?: unknown;
	};
	if (typeof returnUrl !== "string") {
		return undefined;
	}
	const target = new URL(returnUrl, window.location.origin);
	if (target.origin !== window.location.origin) {
		return undefined;
	}
	const callback = new URL(callbackUrl, window.location.origin).searchParams;
	const status = callback.get(STATUS_PARAM);
	if (isStatus(status)) {
		// not every Keycloak version names the action
		const action =
			callback.get(ACTION_PARAM) ??
			(typeof idpAction === "string" ? idpAction : undefined);
		storeResult({ action, status });
	}
	return `${target.pathname}${target.search}${target.hash}`;
}

/**
 * The result of an IDP action that the login callback kept with {@link idpActionReturnUrl}, removed once read so it is
 * reported only once; `undefined` when there is none, or it is older than a few minutes.
 *
 * @internal
 */
export function takeIdpActionResult(): IdpActionResult | undefined {
	let stored: string | null;
	try {
		stored = sessionStorage.getItem(STORAGE_KEY);
		sessionStorage.removeItem(STORAGE_KEY);
	} catch {
		return undefined;
	}
	if (stored === null) {
		return undefined;
	}
	try {
		const { action, status, at } = JSON.parse(stored) as Partial<StoredResult>;
		if (
			!isStatus(status) ||
			typeof at !== "number" ||
			Date.now() - at > MAX_AGE_MS
		) {
			return undefined;
		}
		return { action: typeof action === "string" ? action : undefined, status };
	} catch {
		return undefined;
	}
}
