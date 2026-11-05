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
