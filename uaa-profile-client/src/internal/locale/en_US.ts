// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { LocalizationTree } from "@com.mgmtp.a12.utils/utils-localization";

export const en_US: LocalizationTree = {
	locale: {
		locale: "en_US",
		text: "English (USA)"
	},
	uaaProfile: {
		tab: {
			profile: "Profile"
		},
		section: {
			info: "General information",
			password: "Change password"
		},
		field: {
			username: "Username",
			displayName: "Display name",
			firstName: "First name",
			lastName: "Last name",
			email: "Email"
		},
		action: {
			edit: "Edit",
			save: "Save",
			cancel: "Cancel",
			editAtIdp: "Edit at identity provider",
			changePassword: "Change password",
			retry: "Try again",
			dismiss: "Dismiss"
		},
		password: {
			description:
				"You will be taken to the identity provider and returned here afterwards."
		},
		option: {
			yes: "Yes",
			no: "No"
		},
		state: {
			loading: "Loading profile",
			loadFailed: "The profile could not be loaded.",
			saveFailed: "The changes could not be saved.",
			actionFailed: "The identity provider could not be reached.",
			actionNotSupported: "The action is not supported"
		},
		actionResult: {
			passwordChanged: "Your password has been changed.",
			profileUpdated: "Your profile has been updated.",
			success: "The change at the identity provider is done.",
			cancelled: "The change at the identity provider was cancelled.",
			error: "The change at the identity provider failed."
		}
	}
};
