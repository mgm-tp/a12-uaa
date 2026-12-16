// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { useNavigate } from "react-router-dom";
import {
	UaaClient,
	UaaOidcUser,
	UaaSignoutResponse
} from "@com.mgmtp.a12.uaa/uaa-authentication-client";
import { idpActionReturnUrl } from "@com.mgmtp.a12.uaa/uaa-profile-client";
import { uaaClientConfigure } from "../uaaConfiguration.js";

export function SignInRedirect() {
	const navigate = useNavigate();
	// by the window, not by the popupAuthentication setting: a Keycloak action of the profile comes back here in the
	// main window also when the login runs in a popup
	if (!window.opener) {
		const errorCallback = (_error: any) => {
			navigate("/");
		};
		const successCallback = (user: UaaOidcUser) => {
			// back to the page that started a Keycloak action, e.g. UPDATE_PASSWORD on /setting; the result waits for the
			// profile in the session storage. Replaced, so Back does not return to the callback
			navigate(idpActionReturnUrl(user.state) ?? "/", { replace: true });
		};
		UaaClient.getOidcClient().initConnector();
		UaaClient.getOidcClient()
			.processLoginCallback()
			.then(successCallback)
			.catch(errorCallback);
	} else {
		UaaClient.getOidcClient().initConnector();
		UaaClient.getOidcClient().processLoginCallbackPopup?.();
	}
	return <></>;
}

export function SignOutRedirect() {
	const navigate = useNavigate();
	if (
		!uaaClientConfigure.offlineSelfConfigure?.oidc?.popupAuthentication &&
		!uaaClientConfigure.overrideClientConfigures?.oidc?.popupAuthentication
	) {
		const errorCallback = (_error: any) => {
			navigate("/");
		};
		const successCallback = (_response: UaaSignoutResponse) => {
			navigate("/");
		};
		UaaClient.getOidcClient()
			.processLogoutCallback()
			.then(successCallback)
			.catch(errorCallback);
	} else {
		UaaClient.getOidcClient().processLogoutCallbackPopup?.();
	}
	return <></>;
}
