// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { initializeKeys } from "@com.mgmtp.a12.utils/utils-localization";

/**
 * Localization keys of the built-in texts. An application overrides any of them in its own localization tree.
 */
export const PROFILE_KEYS = {
	uaaProfile: {
		tab: {
			profile: ""
		},
		section: {
			info: "",
			password: ""
		},
		field: {
			username: "",
			displayName: "",
			firstName: "",
			lastName: "",
			email: ""
		},
		action: {
			edit: "",
			save: "",
			cancel: "",
			editAtIdp: "",
			changePassword: "",
			retry: "",
			dismiss: ""
		},
		password: {
			description: ""
		},
		option: {
			yes: "",
			no: ""
		},
		state: {
			loading: "",
			loadFailed: "",
			saveFailed: "",
			actionFailed: "",
			actionNotSupported: ""
		},
		actionResult: {
			passwordChanged: "",
			profileUpdated: "",
			success: "",
			cancelled: "",
			error: ""
		}
	}
};

initializeKeys(PROFILE_KEYS);
