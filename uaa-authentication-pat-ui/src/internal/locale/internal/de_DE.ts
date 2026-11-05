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
