// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { LocalizationTree } from "@com.mgmtp.a12.utils/utils-localization";

export const de_DE: LocalizationTree = {
	locale: {
		locale: "de_DE",
		text: "Deutsch (Deutschland)"
	},
	auth: {
		error: {
			authenticationfailed:
				"Authentifizierung ist fehlgeschlagen! Evtl. falsche Benutzer und/oder Passwort-Eingabe?",
			logoutfailed: "Abmeldung fehlgeschlagen!"
		},
		form: {
			title: "Login",
			username: {
				label: "Benutzername",
				error: "Geben Sie bitte den Benutzernamen an"
			},
			password: {
				label: "Passwort",
				error: "Geben Sie bitte das Passwort an",
				reset: {
					label: "Passwort vergesse"
				}
			},
			submit: {
				label: "Anmelden"
			}
		}
	}
};
