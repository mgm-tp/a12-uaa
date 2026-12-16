// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { initializeKeys } from "@com.mgmtp.a12.utils/utils-localization";

export const AUTH_KEYS = {
	auth: {
		error: {
			/** Key of the error text for an authentication failure */
			authenticationfailed: "",
			/** Key of the error text for an authentication failure */
			logoutfailed: ""
		},
		form: {
			/** Key of the title of the login page */
			title: "",
			username: {
				/** Key of the label for the username input of the login page */
				label: "",
				/** Key of the error text for empty username input of the login page */
				error: ""
			},
			password: {
				/** Key of the label for the password input of the login page */
				label: "",
				/** Key of the error text for empty password input of the login page */
				error: "",
				reset: {
					/** Key of the reset password button of the login page */
					label: ""
				}
			},
			submit: {
				/** Key of the submit button of the login page */
				label: ""
			}
		}
	}
};

initializeKeys(AUTH_KEYS);
