// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
	BUILT_IN_IDS,
	EDIT_MODE,
	IDP_ACTION,
	INPUT_TYPE
} from "../constants.js";
import { PROFILE_KEYS } from "../locale/keys.js";
import { ProfileDefaults } from "../resolve/resolve.js";
import { ProfileData } from "../types.js";
import { AuthenticationType } from "@com.mgmtp.a12.uaa/uaa-authentication-client";

const KEYS = PROFILE_KEYS.uaaProfile;
const { tab: TAB, section: SECTION, field: FIELD } = BUILT_IN_IDS;

export const BUILT_IN: ProfileDefaults<ProfileData> = {
	tabs: [{ id: TAB.PROFILE, label: KEYS.tab.profile, order: 100 }],
	sections: [
		{
			id: SECTION.INFO,
			tab: TAB.PROFILE,
			label: KEYS.section.info,
			order: 100,
			deepLink: { action: IDP_ACTION.UPDATE_PROFILE }
		},
		{
			id: SECTION.PASSWORD,
			tab: TAB.PROFILE,
			label: KEYS.section.password,
			description: KEYS.password.description,
			order: 200,
			editMode: EDIT_MODE.DEEP_LINK,
			deepLink: {
				action: IDP_ACTION.UPDATE_PASSWORD,
				actionButtonLabel: KEYS.action.changePassword
			},
			visible: ctx =>
				ctx.authType === AuthenticationType.OAUTH2 ||
				ctx.authType === AuthenticationType.SAML
		}
	],
	fields: [
		{ key: FIELD.AVATAR, order: 50, value: "additionalProperties.picture" },
		{ key: FIELD.USERNAME, label: KEYS.field.username, order: 100 },
		{
			key: FIELD.DISPLAY_NAME,
			label: KEYS.field.displayName,
			order: 200
		},
		{
			key: FIELD.FIRST_NAME,
			label: KEYS.field.firstName,
			order: 300
		},
		{
			key: FIELD.LAST_NAME,
			label: KEYS.field.lastName,
			order: 400
		},
		{
			key: FIELD.EMAIL,
			label: KEYS.field.email,
			order: 500,
			input: INPUT_TYPE.EMAIL
		}
	]
};
