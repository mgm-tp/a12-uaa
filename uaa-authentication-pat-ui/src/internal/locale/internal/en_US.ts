/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED “AS IS” AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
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
