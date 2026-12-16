// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

/** The values of {@link EditMode}. */
export const EDIT_MODE = {
	IN_APP: "in-app",
	DEEP_LINK: "deep-link",
	READ_ONLY: "read-only"
} as const;

/** The values of {@link InputType}. */
export const INPUT_TYPE = {
	TEXT: "text",
	NUMBER: "number",
	EMAIL: "email",
	TEL: "tel",
	/** One of the field's `options`, in a drop-down list. */
	SELECT: "select",
	DATE: "date",
	/** A tick box for a boolean value: ticked only for `true`. Read mode shows "Yes" or "No". */
	CHECKBOX: "checkbox",
	/** One of the field's `options`, as radio buttons. */
	RADIO: "radio",
	/** Any of the field's `options`, as tick boxes. The value is an array of option values. */
	CHECKBOX_GROUP: "checkbox-group"
} as const;

/**
 * Common IDP action names for {@link IdpProvider}. With Keycloak they are the ids of its required actions; a provider
 * may support further names.
 */
export const IDP_ACTION = {
	UPDATE_PASSWORD: "UPDATE_PASSWORD",
	CONFIGURE_TOTP: "CONFIGURE_TOTP",
	UPDATE_PROFILE: "UPDATE_PROFILE",
	UPDATE_EMAIL: "UPDATE_EMAIL",
	/** Keycloak's id is lower case; the realm must enable the required action and grant the role to delete. */
	DELETE_ACCOUNT: "delete_account"
} as const;

/** How an IDP action ended, as Keycloak reports it in `kc_action_status`. See {@link IdpActionResult}. */
export const IDP_ACTION_STATUS = {
	SUCCESS: "success",
	CANCELLED: "cancelled",
	ERROR: "error"
} as const;
export type IdpActionStatus =
	(typeof IDP_ACTION_STATUS)[keyof typeof IDP_ACTION_STATUS];

/** Ids of the built-in tabs, sections and fields, to change or hide them in {@link ProfileConfig}. */
export const BUILT_IN_IDS = {
	tab: {
		PROFILE: "profile"
	},
	section: {
		INFO: "info",
		PASSWORD: "password"
	},
	field: {
		AVATAR: "avatar",
		USERNAME: "username",
		DISPLAY_NAME: "displayName",
		FIRST_NAME: "firstName",
		LAST_NAME: "lastName",
		EMAIL: "email"
	}
} as const;

/** Names of the built-in providers in the self-configuration `provider.name`. */
export const PROVIDER_NAME = {
	KEYCLOAK: "keycloak",
	LINK: "link",
	NONE: "none"
} as const;
export type ProviderName = (typeof PROVIDER_NAME)[keyof typeof PROVIDER_NAME];
