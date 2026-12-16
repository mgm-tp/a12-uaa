// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { useSelector } from "react-redux";
import {
	AuthenticationState,
	UaaSelectors
} from "@com.mgmtp.a12.uaa/uaa-authentication-client";
import { ProgressIndicator } from "@com.mgmtp.a12.widgets/widgets-core";
import { AppContent } from "./AppContent.js";
import { SampleLoginPage } from "../common/components/SampleLoginPage.js";
import { LocalizationProvider } from "../common/localization/LocalizationProvider.js";

export function App() {
	const authenticatedState = useSelector(UaaSelectors.state);

	return (
		<LocalizationProvider>
			{authenticatedState === AuthenticationState.NOT_AUTHENTICATED && (
				<SampleLoginPage />
			)}
			{authenticatedState === AuthenticationState.AUTHENTICATED && (
				<AppContent />
			)}
			{authenticatedState === AuthenticationState.AUTHENTICATING && (
				<ProgressIndicator label="Logging In..." id="loading-medium" />
			)}
		</LocalizationProvider>
	);
}
