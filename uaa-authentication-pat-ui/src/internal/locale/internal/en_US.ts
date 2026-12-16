// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { LocalizationTree } from "@com.mgmtp.a12.utils/utils-localization";

export const en_US: LocalizationTree = {
	locale: {
		locale: "en_US",
		text: "English (USA)"
	},
	pat: {
		title: "Personal access tokens",
		list: {
			name: "Name",
			created: "Created",
			expires: "Expires",
			lastUsed: "Last used",
			never: "Never",
			unused: "Never used",
			expired: "Expired",
			empty: "You have no personal access tokens yet."
		},
		action: {
			openCreate: "Generate new token",
			create: "Generate token",
			revoke: "Revoke",
			copy: "Copy",
			close: "Done",
			cancel: "Cancel"
		},
		create: {
			title: "New token",
			name: {
				label: "Token name",
				error: "A name is required"
			},
			lifetime: {
				label: "Valid for (days)",
				hint: "Leave empty and the token will never expire.",
				error: "Enter a whole number of days greater than zero",
				required: "An expiry day is required"
			}
		},
		revoke: {
			title: "Revoke this token?",
			warning:
				"Revoking is permanent. Anything still authenticating with this token stops working immediately."
		},
		created: {
			title: "Token created",
			warning:
				"Copy this token now. It is shown exactly once and cannot be retrieved again.",
			copied: "Token copied to the clipboard."
		}
	}
};
