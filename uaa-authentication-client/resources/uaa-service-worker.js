// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

let idToken;
let authenticationType;
const urls = new Set();

self.addEventListener("message", event => {
	if (event.data && event.data.action === "POST_URL") {
		event.data.data.forEach(url => urls.add(url));
	}

	if (event.data && event.data.action === "POST_TOKEN") {
		idToken = event.data.data ?? idToken;
		authenticationType = event.data.type ?? authenticationType;
	}
});

self.addEventListener("fetch", fetchEvent => {
	const url = new URL(fetchEvent.request.url);
	const checkUrl = urls.has(url.href);
	const tokenAuthentication =
		authenticationType === "OAUTH2" ? "Bearer" : "UAABearer";
	const checkAuthorHeader = fetchEvent.request.headers.get("Authorization");
	if (idToken && checkUrl && !checkAuthorHeader) {
		const headers = fetchEvent.request.headers;
		const headersAppend = new Headers(headers);

		headersAppend.append("Authorization", `${tokenAuthentication} ${idToken}`);

		const modifiedRequest = new Request(fetchEvent.request, {
			headers: headersAppend,
			mode: "cors"
		});

		fetchEvent.respondWith(fetch(modifiedRequest));
	}
});

self.addEventListener("install", function (event) {
	event.waitUntil(self.skipWaiting());
});

self.addEventListener("activate", function (event) {
	event.waitUntil(self.clients.claim());
});
