// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging";

import { AuthenticationType } from "./interfaces/index.js";

const logger = LoggerFactory.getLogger("UAA/Service-worker");

export namespace UAAServiceWorker {
	/**
	 *
	 * @param urls
	 */
	export function register(urls: string[]) {
		const scriptUrl = "uaa-service-worker.js";
		const message = {
			action: "POST_URL",
			data: urls
		};
		const msg = new MessageChannel();
		if ("serviceWorker" in navigator) {
			window.addEventListener("load", function () {
				navigator.serviceWorker.register(scriptUrl).catch(error => {
					logger.error("Register service worker failed: ", error);
				});
			});
			navigator.serviceWorker.ready.then(registration => {
				registration.active?.postMessage(message, [msg.port2]);
			});
		}
	}

	/**
	 * @param token
	 * @param authenticationType
	 * @internal
	 */
	export function postToken(
		token: string,
		authenticationType: AuthenticationType
	) {
		const msg = new MessageChannel();
		const message = {
			action: "POST_TOKEN",
			data: token,
			type: authenticationType
		};
		if ("serviceWorker" in navigator) {
			navigator.serviceWorker.ready.then(registration => {
				registration.active?.postMessage(message, [msg.port2]);
			});
		}
	}

	/**
	 *
	 */
	export function unregister() {
		if ("serviceWorker" in navigator) {
			navigator.serviceWorker.ready
				.then(registration => {
					registration.unregister();
				})
				.catch(error => {
					logger.error(error.message);
				});
		}
	}
}
