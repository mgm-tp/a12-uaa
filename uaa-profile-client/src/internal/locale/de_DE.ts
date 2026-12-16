// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { LocalizationTree } from "@com.mgmtp.a12.utils/utils-localization";

export const de_DE: LocalizationTree = {
	locale: {
		locale: "de_DE",
		text: "Deutsch (Deutschland)"
	},
	uaaProfile: {
		tab: {
			profile: "Profil"
		},
		section: {
			info: "Allgemeine Informationen",
			password: "Passwort ändern"
		},
		field: {
			username: "Benutzername",
			displayName: "Anzeigename",
			firstName: "Vorname",
			lastName: "Nachname",
			email: "E-Mail"
		},
		action: {
			edit: "Bearbeiten",
			save: "Speichern",
			cancel: "Abbrechen",
			editAtIdp: "Beim Identity Provider bearbeiten",
			changePassword: "Passwort ändern",
			retry: "Erneut versuchen",
			dismiss: "Schließen"
		},
		password: {
			description:
				"Sie werden zum Identity Provider weitergeleitet und danach hierher zurückgebracht."
		},
		option: {
			yes: "Ja",
			no: "Nein"
		},
		state: {
			loading: "Profil wird geladen",
			loadFailed: "Das Profil konnte nicht geladen werden.",
			saveFailed: "Die Änderungen konnten nicht gespeichert werden.",
			actionFailed: "Der Identity Provider ist nicht erreichbar.",
			actionNotSupported: "Die Aktion wird nicht unterstützt"
		},
		actionResult: {
			passwordChanged: "Ihr Passwort wurde geändert.",
			profileUpdated: "Ihr Profil wurde aktualisiert.",
			success: "Die Änderung beim Identity Provider ist abgeschlossen.",
			cancelled: "Die Änderung beim Identity Provider wurde abgebrochen.",
			error: "Die Änderung beim Identity Provider ist fehlgeschlagen."
		}
	}
};
