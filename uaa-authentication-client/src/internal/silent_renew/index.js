// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { UserManager } from "oidc-client-ts";

function createUserManager(config) {
	return new UserManager(config);
}

function processSilentRenew() {
	const authenticationType = sessionStorage.getItem("authenticationType");
	if (authenticationType === "OAUTH2") {
		const mgr = createUserManager({});
		mgr.signinSilentCallback();
	}
}

processSilentRenew();
