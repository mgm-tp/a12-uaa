// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { LocalizationTree } from "@com.mgmtp.a12.utils/utils-localization";

export const de_DE: LocalizationTree = {
	locale: {
		locale: "de_DE",
		text: "Deutsch"
	},
	pat: {
		title: "Persönliche Zugriffstoken",
		list: {
			name: "Name",
			created: "Erstellt",
			expires: "Gültig bis",
			lastUsed: "Zuletzt verwendet",
			never: "Unbegrenzt",
			unused: "Nie verwendet",
			expired: "Abgelaufen",
			empty: "Sie haben noch keine persönlichen Zugriffstoken."
		},
		action: {
			openCreate: "Neues Token erzeugen",
			create: "Token erzeugen",
			revoke: "Widerrufen",
			copy: "Kopieren",
			close: "Fertig",
			cancel: "Abbrechen"
		},
		create: {
			title: "Neues Token",
			name: {
				label: "Token-Name",
				error: "Ein Name ist erforderlich"
			},
			lifetime: {
				label: "Gültig für (Tage)",
				hint: "Leer lassen, dann läuft das Token nie ab.",
				error: "Geben Sie eine ganze Anzahl von Tagen größer als null ein",
				required: "Eine Gültigkeitsdauer in Tagen ist erforderlich"
			}
		},
		revoke: {
			title: "Dieses Token widerrufen?",
			warning:
				"Ein Widerruf ist endgültig. Alles, was sich noch mit diesem Token authentifiziert, funktioniert sofort nicht mehr."
		},
		created: {
			title: "Token erstellt",
			warning:
				"Kopieren Sie dieses Token jetzt. Es wird genau einmal angezeigt und kann nicht erneut abgerufen werden.",
			copied: "Token in die Zwischenablage kopiert."
		}
	}
};
