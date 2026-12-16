// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { useCallback, useContext } from "react";

import {
	localizableFromLocalizationTreeMap,
	LocalizationTree,
	LocalizationTreeMap
} from "@com.mgmtp.a12.utils/utils-localization";
import { LocalizerContext } from "@com.mgmtp.a12.utils/utils-localization-react";

import { de_DE } from "./de_DE.js";
import { en_US } from "./en_US.js";

const DEFAULT_TRANSLATIONS: LocalizationTreeMap = {
	en: en_US,
	de: de_DE
};

function lookup(tree: LocalizationTree, key: string): string | undefined {
	const resolved = key
		.split(".")
		.reduce<
			LocalizationTree | string | undefined
		>((node, segment) => (typeof node === "object" && node !== null ? (node[segment] as LocalizationTree | string | undefined) : undefined), tree);
	return typeof resolved === "string" ? resolved : undefined;
}

/**
 * Labels in the config are localization keys or plain text: a key resolves through the application's localizer, then
 * the built-in translations, and anything else is shown as it is.
 */
export function useLocalize(): (keyOrText: string) => string {
	const localizer = useContext(LocalizerContext).localizer;
	return useCallback(
		(keyOrText: string) =>
			localizer(
				localizableFromLocalizationTreeMap(keyOrText, DEFAULT_TRANSLATIONS)
			) ??
			lookup(en_US, keyOrText) ??
			keyOrText,
		[localizer]
	);
}
