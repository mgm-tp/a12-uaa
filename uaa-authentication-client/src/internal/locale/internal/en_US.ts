// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { LocalizationTree } from "@com.mgmtp.a12.utils/utils-localization";

export const en_US: LocalizationTree = {
	locale: {
		locale: "en_US",
		text: "English (USA)"
	},
	auth: {
		error: {
			authenticationfailed:
				"Authentication failed! Maybe wrong username password combination?",
			logoutfailed: "Logout failed!"
		},
		form: {
			title: "Login",
			username: {
				label: "Username",
				error: "Username is required"
			},
			password: {
				label: "Password",
				error: "Password is required",
				reset: {
					label: "Password forgotten"
				}
			},
			submit: {
				label: "Login"
			}
		}
	}
};
