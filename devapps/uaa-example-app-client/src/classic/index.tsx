// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import "../common/ServiceWorker.js";
import { createRoot } from "react-dom/client";
import { Route, Routes } from "react-router";

import { store } from "./reduxSetup.js";
import {
	UaaFilters,
	UaaProvider,
	UaaSelectors
} from "@com.mgmtp.a12.uaa/uaa-authentication-client";
import { RestServerConnector } from "@com.mgmtp.a12.utils/utils-connector";
import {
	SignInRedirect,
	SignOutRedirect
} from "../common/uaa/redirectComponents.js";
import "@com.mgmtp.a12.widgets/widgets-core/styles/basic.css";
import { BrowserRouter } from "react-router-dom";
import "../common/dev.config.js";
import {
	DEVAPPS_CONFIGURATION,
	tokenConfigure,
	uaaClientConfigure
} from "../common/uaaConfiguration.js";
import { ThemeContextProvider } from "../common/components/ThemeContextProvider.js";
import { App } from "./App.js";

const requestFilter = [
	new UaaFilters.AuthorizationHeaderFilter(
		() => store.getState() as { uaa: UaaSelectors.UaaSlice },
		tokenConfigure
	)
];
const responseFilters = [
	new UaaFilters.TokenResponseFilter(tokenConfigure),
	new UaaFilters.ResponseFilter401()
];
const serverConnector = new RestServerConnector(
	`${DEVAPPS_CONFIGURATION.serverUrl}`,
	requestFilter,
	responseFilters
);

const classicUaaConfig = {
	...uaaClientConfigure,
	store,
	overrideClientConfigures: {
		...uaaClientConfigure.overrideClientConfigures,
		local: { serverConnector }
	}
};

const root = document.getElementById("root");

if (root) {
	createRoot(root).render(
		<ThemeContextProvider>
			<UaaProvider store={store} clientConfigure={classicUaaConfig}>
				<BrowserRouter>
					<Routes>
						<Route path="/" element={<App />} />
						<Route path="/setting" element={<App />} />
						<Route path="/callback" element={<SignInRedirect />} />
						<Route path="/logout" element={<SignOutRedirect />} />
					</Routes>
				</BrowserRouter>
			</UaaProvider>
		</ThemeContextProvider>
	);
}
