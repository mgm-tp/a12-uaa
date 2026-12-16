// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
	useDispatch,
	useSelector
} from "react-redux";
import type { Action as ReduxAction } from "redux";

import { LocalizedModelText } from "@com.mgmtp.a12.utils/utils-localization";
import { Select } from "@com.mgmtp.a12.widgets/widgets-core";
import { Localization } from "./localization.js";
import { LocalizerContext } from "@com.mgmtp.a12.utils/utils-localization-react";
import React from "react";

const listSupportLocales: LocalizedModelText = [
	{
		locale: "de_DE",
		text: "Deutsch (Deutschland)"
	},
	{
		locale: "en_US",
		text: "English (USA)"
	},
	{
		locale: "vi_VN",
		text: "Vietnam"
	}
];
export const LocaleSelect = function () {
	const locale = useSelector((state: any) => state.appReducer.locale);
	const { localizer } = React.useContext(LocalizerContext);

	const dispatch = useDispatch();
	const label = localizer({ key: "label" });
	return (
		<Select
			label={label}
			value={locale}
			items={listSupportLocales.map(localized => ({
				label: localized.text,
				value: localized.locale
			}))}
			onValueChanged={value => {
				const option = listSupportLocales.find(
					({ locale }) => locale === value
				);
				if (option) {
					sessionStorage.setItem("locale", value);
					dispatch(Localization.setLocale(option.locale) as ReduxAction);
				}
			}}
		/>
	);
};
