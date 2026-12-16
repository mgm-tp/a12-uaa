// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
	AuthenticationState,
	UaaClient,
	UaaClientConfiguration,
	UaaSecureStorage,
	UaaSelectors
} from "@com.mgmtp.a12.uaa/uaa-authentication-client";
import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging";
import { DEVAPPS_CONFIGURATION } from "../uaaConfiguration.js";
import { generateNonce } from "./nonce.js";

/*
 This file is used for login with Oauth2 authentication type only - Template project and TMT use the same code
 */

window.addEventListener("beforeunload", () => {
	localStorage.removeItem("isLoggedIn");
});

window.addEventListener("storage", (event: StorageEvent) => {
	localStorage.setItem("isLoggedIn", "true");
});

const logger = LoggerFactory.getLogger("uaa/integration");

export function isRedirectFromKeyCloak() {
	const appURL = new URL(window.location.href);
	return appURL.searchParams.has("state");
}

/**
 * Initializes the {@link UaaClient} which handles the login from Keycloak and propagates it to UAA.
 *
 * Initially called when starting the application.
 */
export async function uaaIntegration(
	clientConfiguration: UaaClientConfiguration
) {
	await UaaClient.init(clientConfiguration);

	const appURL = new URL(window.location.href);
	const uaaOidcClient = UaaClient.getOidcClient();

	if (isRedirectFromKeyCloak()) {
		try {
			logger.info("UAA process for callback.");
			uaaOidcClient.initConnector();
			await uaaOidcClient.processLoginCallback();
		} catch {
			// Restart the login process with a fresh nonce
			uaaOidcClient.login({ nonce: generateNonce() });
		} finally {
			// Remove keycloak params from the url
			const baseUrl = `${appURL.origin}${appURL.pathname}`;
			window.history.pushState("name", "", baseUrl);
		}
	} else {
		logger.info("Start trigger UAA process for login.");
		const authenticatedState = UaaSelectors.state(
			clientConfiguration.store?.getState()
		);
		const isNotAuthenticated =
			authenticatedState === AuthenticationState.NOT_AUTHENTICATED;

		if (isNotAuthenticated) {
			uaaOidcClient.login({ nonce: generateNonce() });
		}
	}
}

export const shareToken = async () => {
	UaaSecureStorage.getInstance().initShareSecuredData(
		[
			"access_token",
			"authenticationType",
			`oidc.user:${DEVAPPS_CONFIGURATION.idpUrl}/realms/${DEVAPPS_CONFIGURATION.idpRealm}:${DEVAPPS_CONFIGURATION.idpClientId}`
		],
		() => !sessionStorage.getItem("access_token")
	);
};
