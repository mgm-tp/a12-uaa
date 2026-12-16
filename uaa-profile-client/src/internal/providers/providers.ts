// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { Store } from "redux";

import {
	AuthenticationType,
	UaaClient,
	UaaOidcClient,
	UaaSelectors
} from "@com.mgmtp.a12.uaa/uaa-authentication-client";

import { IDP_ACTION, PROVIDER_NAME } from "../constants.js";
import { IdpProvider } from "../types.js";

// UaaProfile binds the store it runs in, so the built-in providers can read the auth type without a context argument.
let boundStore: Store | undefined;

/** @internal */
export function bindProviderStore(store: Store | undefined): void {
	boundStore = store;
}

function currentAuthType(): AuthenticationType | undefined {
	if (!boundStore) {
		return undefined;
	}
	try {
		return UaaSelectors.authenticationType(boundStore.getState());
	} catch {
		return undefined;
	}
}

function withReturnUrl(url: string): string {
	return url
		.split("{returnUrl}")
		.join(encodeURIComponent(window.location.href));
}

function openPage(url: string, inNewTab: boolean): Promise<void> {
	if (inNewTab) {
		window.open(url, "_blank", "noopener,noreferrer");
	} else {
		window.location.assign(url);
	}
	return Promise.resolve();
}

/**
 * Settles with the redirect, or as soon as the browser starts to leave the page. oidc-client-ts settles its redirect
 * only when the page comes back (`pageshow`); after "Stay" in the browser's "Leave site?" dialog it would stay pending
 * for good, and so would the action.
 */
function untilLeaving(redirect: () => Promise<void>): Promise<void> {
	let leave = (): void => undefined;
	const leaving = new Promise<void>(resolve => {
		leave = () => resolve();
		window.addEventListener("beforeunload", leave, { once: true });
	});
	return Promise.race([redirect(), leaving]).finally(() =>
		window.removeEventListener("beforeunload", leave)
	);
}

function notSupported(name: string): Promise<void> {
	return Promise.reject(new Error(`IDP action ${name} is not supported`));
}

function isUsableUrl(url: string | undefined): url is string {
	return !!url && /^https?:\/\//.test(url) && !url.includes("/undefined");
}

/** Options of the built-in providers, from the merged `ProviderSetting`, which documents them. */
export interface ProviderOptions {
	/** Action name to the IDP page that performs it. In every URL, `{returnUrl}` is replaced with the current page. */
	readonly actionUrls?: Readonly<Record<string, string>>;
	/** Whether an action opens its page in a new tab. Defaults to `false`. */
	readonly openInNewTab?: boolean;
}

/**
 * Provider for Keycloak over OIDC, the default on OAUTH2. Needs no configuration:
 *
 * - On an OAUTH2 login, every action is started as a Keycloak application-initiated action, by an authorization
 *   request with `kc_action=<name>`, e.g. `UPDATE_PROFILE`, `UPDATE_PASSWORD` or `CONFIGURE_TOTP`; the realm must
 *   have the matching required action enabled. The authentication state stays as it is. Keycloak ends the action at
 *   the app's login callback, with the current page as `state.returnUrl` of the user the callback returns.
 *   {@link idpActionReturnUrl} turns it into the page to go back to, and keeps the result of the action for the
 *   profile to report.
 * - Otherwise, and with `openInNewTab` when the action has a page, an action opens its page in `actionUrls`.
 *   `UPDATE_PROFILE` falls back to the account console derived from the OIDC settings:
 *   `{idpBaseUrl}/realms/{realmName}/account?referrer={clientId}&referrer_uri={current page}`.
 *
 * Keycloak shows its "Back to application" link only when the current page matches a valid redirect URI of the client.
 */
export function keycloakProvider(options: ProviderOptions = {}): IdpProvider {
	const derivedAccountUrl = (): string | undefined => {
		let oidc: ReturnType<typeof UaaClient.getOidcConfiguration> | undefined;
		try {
			oidc = UaaClient.getOidcConfiguration();
		} catch {
			// an app without OIDC configuration, e.g. SAML only
			return undefined;
		}
		if (
			!isUsableUrl(oidc?.authority) ||
			!oidc.client_id ||
			oidc.client_id === "undefined"
		) {
			return undefined;
		}
		const authority = oidc.authority.replace(/\/+$/, "");
		return `${authority}/account?referrer=${encodeURIComponent(oidc.client_id)}&referrer_uri=${encodeURIComponent(window.location.href)}`;
	};
	const redirect = (): UaaOidcClient["redirectToIdp"] =>
		currentAuthType() === AuthenticationType.OAUTH2
			? UaaClient.getOidcClient().redirectToIdp
			: undefined;
	const openInNewTab = options.openInNewTab ?? false;
	const pageOf = (name: string): string | undefined => {
		const url = options.actionUrls?.[name];
		if (typeof url === "string") {
			return withReturnUrl(url);
		}
		return name === IDP_ACTION.UPDATE_PROFILE ? derivedAccountUrl() : undefined;
	};

	return {
		id: PROVIDER_NAME.KEYCLOAK,
		supportsAction: name =>
			redirect() !== undefined || pageOf(name) !== undefined,
		startIdpAction: name => {
			const page = pageOf(name);
			const redirectToIdp = redirect();
			// a Keycloak action cannot run in a new tab: the login callback and its tokens would land there
			if (redirectToIdp && !(openInNewTab && page)) {
				// a new login would set the state to AUTHENTICATING and log the user out if the redirect fails
				return untilLeaving(() =>
					redirectToIdp({
						extraQueryParams: { kc_action: name },
						state: { returnUrl: window.location.href, idpAction: name }
					})
				);
			}
			return page ? openPage(page, openInNewTab) : notSupported(name);
		}
	};
}

/**
 * Provider for any IDP and auth type, SAML included: every action is a plain link to the IDP's own page. It supports
 * exactly the actions listed in `actionUrls`.
 */
export function linkProvider(options: ProviderOptions = {}): IdpProvider {
	const actionUrls = options.actionUrls ?? {};
	const openInNewTab = options.openInNewTab ?? false;
	return {
		id: PROVIDER_NAME.LINK,
		supportsAction: name => typeof actionUrls[name] === "string",
		startIdpAction: name => {
			const url = actionUrls[name];
			return typeof url === "string"
				? openPage(withReturnUrl(url), openInNewTab)
				: notSupported(name);
		}
	};
}

/** @internal */
export const noopProvider: IdpProvider = {
	id: PROVIDER_NAME.NONE,
	supportsAction: () => false,
	startIdpAction: notSupported
};
