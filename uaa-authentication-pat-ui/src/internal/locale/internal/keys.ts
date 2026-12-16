// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { initializeKeys } from "@com.mgmtp.a12.utils/utils-localization";

/**
 * Localization keys of the PAT self-service UI. An application overrides any of these in its own localization tree.
 */
export const PAT_KEYS = {
	pat: {
		/** Key of the title of the token management screen */
		title: "",
		list: {
			/** Key of the column header for the token name */
			name: "",
			/** Key of the column header for the creation date */
			created: "",
			/** Key of the column header for the expiry date */
			expires: "",
			/** Key of the column header for the last usage date */
			lastUsed: "",
			/** Key of the text shown instead of an expiry date for a non-expiring token */
			never: "",
			/** Key of the text shown instead of a last usage date for a token that was never used */
			unused: "",
			/** Key of the marker for an expired token */
			expired: "",
			/** Key of the text shown when the user has no tokens */
			empty: ""
		},
		action: {
			/** Key of the button that opens the create dialog */
			openCreate: "",
			/** Key of the button that submits the create dialog */
			create: "",
			/** Key of the button that revokes a token */
			revoke: "",
			/** Key of the button that copies the new token to the clipboard */
			copy: "",
			/** Key of the button that closes the shown-once view */
			close: "",
			/** Key of the button that cancels the create dialog */
			cancel: ""
		},
		create: {
			/** Key of the title of the create dialog */
			title: "",
			name: {
				/** Key of the label for the token name input */
				label: "",
				/** Key of the error text for an empty token name */
				error: ""
			},
			lifetime: {
				/** Key of the label for the lifetime input */
				label: "",
				/** Key of the hint that an empty lifetime creates a non-expiring token, shown when that is allowed */
				hint: "",
				/** Key of the error text for a lifetime that is not a positive number of days */
				error: "",
				/** Key of the error text for an empty lifetime when non-expiring tokens are not allowed */
				required: ""
			}
		},
		revoke: {
			/** Key of the title of the revoke confirmation */
			title: "",
			/** Key of the warning that a revocation cannot be undone */
			warning: ""
		},
		created: {
			/** Key of the title of the shown-once view */
			title: "",
			/** Key of the warning that the token is displayed exactly once */
			warning: "",
			/** Key of the confirmation that the token was copied to the clipboard */
			copied: ""
		}
	}
};

initializeKeys(PAT_KEYS);
