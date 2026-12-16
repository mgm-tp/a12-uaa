// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { ComponentType, ReactNode } from "react";

import { AuthenticationType } from "@com.mgmtp.a12.uaa/uaa-authentication-client";

import {
	EDIT_MODE,
	IdpActionStatus,
	INPUT_TYPE,
	ProviderName
} from "./constants.js";

/**
 * How a section lets the user change its data. The values are listed in {@link EDIT_MODE}.
 *
 * - `in-app`: the section gets an Edit button when it has `inApp.onSave`; fields marked `editable` become inputs.
 * - `deep-link`: read-only, with a button that runs `deepLink.action`, e.g. an IDP action.
 * - `read-only`: display only.
 */
export type EditMode = (typeof EDIT_MODE)[keyof typeof EDIT_MODE];

/** One edit mode for every auth type, or one per auth type. Auth types left out keep the section's default. */
export type EditModeSetting =
	| EditMode
	| Partial<Record<AuthenticationType, EditMode>>;

/** `false` removes the entry; a predicate decides at runtime. */
export type Visibility<TData extends ProfileData = ProfileData> =
	| boolean
	| ((ctx: ProfileContext<TData>) => boolean);

/** Where a field reads its value: a dot path from the root of the profile data, or a getter. */
export type ValueSource<TData extends ProfileData = ProfileData> =
	| string
	| ((data: TData) => unknown);

/** Picks the default display and editor of a field. The values are listed in {@link INPUT_TYPE}. */
export type InputType = (typeof INPUT_TYPE)[keyof typeof INPUT_TYPE];

/** One choice of a `select`, `radio` or `checkbox-group` field. */
export interface Option {
	/** Matched with the field's value as text, so `1` matches `"1"` and `true` matches `"true"`. A pick stores this value. */
	readonly value: string | number | boolean;
	/** Localization key or text. */
	readonly label: string;
}

/**
 * Loads the choices of the built-in `select`, `radio` and `checkbox-group` inputs, once when the field enters editing. Choices that depend on the draft value
 * of another field need a section `component` of the project: an `editModeComponent` sees only its own draft value.
 */
export type OptionsLoader<TData extends ProfileData = ProfileData> = (args: {
	readonly ctx: ProfileContext<TData>;
	readonly signal: AbortSignal;
}) => Promise<readonly Option[]>;

/**
 * Checks the draft value of a changed field. Runs on every change in the section, for each field whose draft differs
 * from its loaded value, so rules that compare fields stay current.
 *
 * @param value the draft value of the field
 * @param draft the draft values of all editable fields of the section, keyed by field `key`
 * @param ctx the profile context: the loaded data, roles and the IDP provider
 * @returns an error message (localization key or text), or `undefined` when the value is valid
 */
export type Validator<TData extends ProfileData = ProfileData> = (
	value: unknown,
	draft: Readonly<Record<string, unknown>>,
	ctx: ProfileContext<TData>
) => string | undefined;

/**
 * Persists the changes of one section.
 *
 * @param changes only the fields of the section whose value changed, keyed by field `key`
 * @param data a copy of `ctx.data` with the changes written to each field's `value` path; fields read through a
 *   getter appear in `changes` only
 * @returns fresh profile data, or nothing to make the profile reload it from the data source
 */
export type SaveHandler<TData extends ProfileData = ProfileData> = (
	changes: Readonly<Record<string, unknown>>,
	data: TData,
	ctx: ProfileContext<TData>
	// an async handler without return statement resolves to void
	// eslint-disable-next-line @typescript-eslint/no-invalid-void-type
) => Promise<TData | void>;

/**
 * Everything the profile shows: the user of the `userProfile` endpoint with its roles, and the metadata. A project
 * extends it with its own top-level keys, filled by its own data source, or puts its data into `additionalProperties`
 * on the server.
 */
export interface ProfileData {
	readonly username: string;
	readonly displayName?: string;
	readonly firstName?: string;
	readonly lastName?: string;
	readonly email?: string;
	/** Everything else the server knows about the user, e.g. `picture`, the URL of the avatar image. */
	readonly additionalProperties?: Readonly<Record<string, unknown>>;
	/** The roles of the user with their access rights; `ctx.hasRole` and `ctx.hasAccessRight` read them. */
	readonly roles?: readonly ProfileRole[];
	/** How the profile is presented; the client configuration wins over it. */
	readonly metadata?: ProfileMetadata;
}

/** A role of the user, with its access rights. */
export interface ProfileRole {
	readonly name: string;
	readonly description?: string;
	readonly accessRights?: readonly {
		readonly name: string;
		readonly description?: string;
	}[];
}

/** The `metadata` of the `userProfile` endpoint, configured with `mgmtp.a12.uaa.authentication.profile.*`. */
export interface ProfileMetadata {
	/** Edit mode of the built-in `info` section per auth type, e.g. `{ LOCAL: "in-app" }`. */
	readonly editMode?: Partial<Record<AuthenticationType, EditMode>>;
	/** Settings of the built-in IDP provider; the client configuration `provider` wins property by property. */
	readonly provider?: ProviderSetting;
	/** Visibility and position per existing tab id; the same for `sections` and `fields`. */
	readonly tabs?: Readonly<
		Record<string, { readonly visible?: boolean; readonly order?: number }>
	>;
	readonly sections?: ProfileMetadata["tabs"];
	readonly fields?: ProfileMetadata["tabs"];
}

/**
 * Settings of the built-in IDP provider, sent as the metadata `provider` and set in {@link ProfileConfig.provider}.
 * In every URL, `{returnUrl}` is replaced with the current page.
 */
export interface ProviderSetting {
	/**
	 * The built-in provider. Unset: `keycloak` on an OAUTH2 login, else `none`.
	 *
	 * - `keycloak`: on an OAUTH2 login, it runs an action as Keycloak application-initiated action, an authorization
	 *   request with `kc_action=<name>`, e.g. `UPDATE_PASSWORD`; the realm must have the matching required action
	 *   enabled. Keycloak ends it at the app's login callback, which goes back with {@link idpActionReturnUrl}, so the
	 *   profile reports the result. On other logins, and with `openInNewTab` when the action has a page, it opens the
	 *   action's page in `actionUrls`.
	 * - `link`: for any IDP and auth type; it opens the action's page in `actionUrls` and supports exactly those
	 *   actions.
	 * - `none`: supports no action.
	 */
	readonly name?: ProviderName;
	/**
	 * IDP page per action name, e.g. `{ UPDATE_PROFILE: "https://idp/account", UPDATE_PASSWORD: "https://idp/password" }`:
	 * the actions of `link`, and of `keycloak` outside an OAUTH2 login or with `openInNewTab`, where an unset
	 * `UPDATE_PROFILE` is the account console derived from the OIDC settings. In the client configuration, `null`
	 * removes an action of the metadata.
	 */
	readonly actionUrls?: Readonly<Record<string, string | null>>;
	/**
	 * Whether an action opens its page in a new tab. `openInNewTab: true` opens the page in a new tab, so the current
	 * page has no way to know the result. Defaults to `false`: the page replaces the current one, and `keycloak` runs
	 * an action on an OAUTH2 login as Keycloak action, which reports its result.
	 */
	readonly openInNewTab?: boolean;
}

/** What a data source gets to load the profile data. */
export interface AuthContext {
	/** The auth type of the UAA store; the only thing the profile takes from it. */
	readonly authType?: AuthenticationType;
}

/**
 * Loads the profile data. The profile calls it when it mounts, when the user logs in again, when the page becomes
 * visible again (e.g. after returning from the IDP) and on `ctx.refresh()`.
 */
export interface ProfileDataSource<TData extends ProfileData = ProfileData> {
	load(ctx: AuthContext, signal: AbortSignal): Promise<TData>;
}

/**
 * Adapter to the identity provider: IDP actions such as editing the profile (`UPDATE_PROFILE`) or changing the
 * password (`UPDATE_PASSWORD`). Action names are shared across providers.
 */
export interface IdpProvider {
	/** Name, used in logs. */
	readonly id: string;
	/**
	 * Whether the IDP can run the named action. A deep-link section whose action it cannot run shows its button
	 * disabled, with a hint on hover.
	 */
	supportsAction(name: string): boolean;
	/** Starts the named action, with a full-page redirect or in a new tab. Rejects when it is not supported. */
	startIdpAction(name: string): Promise<void>;
}

/** How an IDP action that the profile started ended, reported when the IDP returns to the profile. */
export interface IdpActionResult {
	/** The action, e.g. `UPDATE_PASSWORD`. Missing when the IDP did not name it. */
	readonly action?: string;
	readonly status: IdpActionStatus;
}

/**
 * Passed to every predicate, loader, save handler and custom component.
 */
export interface ProfileContext<
	TData extends ProfileData = ProfileData
> extends AuthContext {
	/** The loaded profile data. */
	readonly data: TData;
	/** The active IDP provider. Without one, a provider that supports nothing. */
	readonly idp: IdpProvider;
	hasRole(name: string): boolean;
	hasAccessRight(name: string): boolean;
	/** Reloads the profile data, e.g. after a custom component changed it. */
	refresh(): Promise<void>;
	/**
	 * The ids of the sections with unsaved changes in in-app editing. A section opened for editing and left as it was is
	 * not listed. Leaving the page, e.g. by a reload or a Keycloak action on OAUTH2, loses these changes; by default the
	 * browser asks before, see {@link ProfileConfig.beforeUnload}.
	 */
	readonly unsavedSections: readonly string[];
}

/**
 * A tab. Built-in: `profile`. An entry with a known `id` changes the existing tab; a new `id` adds one.
 */
export interface ProfileTab<TData extends ProfileData = ProfileData> {
	readonly id: string;
	/** Localization key or text. Defaults to the id. */
	readonly label?: string;
	/**
	 * Shown before the label in the tab bar. A string is the name of an icon of the widgets `Icon`, e.g. `"badge"`;
	 * any other element shows as it is, e.g. an SVG. No icon by default.
	 */
	readonly icon?: ReactNode;
	/** Position in the tab bar. `profile` is 100; entries without an order come after the built-ins. */
	readonly order?: number;
	readonly visible?: Visibility<TData>;
	/** Replaces the tab body. Without it, the tab lists its sections. */
	readonly component?: ComponentType<{ readonly ctx: ProfileContext<TData> }>;
}

/**
 * A section inside a tab. Built-in: `info` (100) and `password` (200).
 */
export interface ProfileSection<TData extends ProfileData = ProfileData> {
	readonly id: string;
	/** The tab the section belongs to. Defaults to `profile`. */
	readonly tab?: string;
	/** Heading, as localization key or text. Defaults to the id; `""` shows no heading. */
	readonly label?: string;
	/**
	 * Shown before the heading; a section without heading shows none. A string is the name of an icon of the widgets
	 * `Icon`, e.g. `"work"`; any other element shows as it is, e.g. an SVG. No icon by default.
	 */
	readonly icon?: ReactNode;
	/** Text under the heading, as localization key or text; shown in every edit mode. */
	readonly description?: string;
	readonly order?: number;
	readonly visible?: Visibility<TData>;
	/**
	 * How the section lets the user change its data. Defaults to `in-app` for a section with `inApp.onSave` and
	 * `read-only` otherwise. For `info`, the default comes from the `userProfile` metadata, else `read-only`.
	 * `deep-link` without `deepLink.action` falls back to `read-only`; with an action the provider does not support,
	 * the button shows disabled, with a hint on hover.
	 */
	readonly editMode?: EditModeSetting;
	/**
	 * What the section renders below its heading and description. Without it, the section lists its fields with the
	 * buttons of `deepLink` and `inApp`.
	 */
	readonly component?: ComponentType<{
		readonly ctx: ProfileContext<TData>;
		/** The section's edit mode for the current user, after the fallbacks of `editMode`. */
		readonly editMode: EditMode;
	}>;
	/** The button of deep-link mode. Built-in: the profile update for `info`, the password change for `password`. */
	readonly deepLink?: SectionDeepLink<TData>;
	/** Editing in in-app mode. */
	readonly inApp?: SectionInApp<TData>;
}

/** The button of a section in deep-link mode. Merged property by property, like the section itself. */
export interface SectionDeepLink<TData extends ProfileData = ProfileData> {
	/**
	 * What the button does: the name of an IDP action, run with `ctx.idp.startIdpAction`, e.g. `UPDATE_PASSWORD`, or a
	 * function for anything else. For an action name the provider does not support, e.g. a Keycloak action on a SAML
	 * login without an action URL, the button is disabled and shows "The action is not supported" on hover
	 * (`uaaProfile.state.actionNotSupported`).
	 */
	readonly action?: string | ((ctx: ProfileContext<TData>) => Promise<void>);
	/** Localization key or text. Defaults to "Edit at identity provider". */
	readonly actionButtonLabel?: string;
}

/** Editing of a section in in-app mode. Merged property by property, like the section itself. */
export interface SectionInApp<TData extends ProfileData = ProfileData> {
	/**
	 * Saves the section. Without it the section has no Edit button. Only used by sections that list fields, i.e.
	 * without `component`. Every section is edited and saved on its own.
	 */
	readonly onSave?: SaveHandler<TData>;
	/** Localization key or text. Defaults to "Edit". */
	readonly startEditingButtonLabel?: string;
	/** Localization key or text. Defaults to "Save". */
	readonly saveButtonLabel?: string;
	/** Localization key or text. Defaults to "Cancel". */
	readonly cancelButtonLabel?: string;
}

/**
 * A field inside a section. Built-in: `avatar` (50, shown with the name at the top of `info`), `username` (100),
 * `displayName` (200), `firstName` (300), `lastName` (400) and `email` (500), shown also without a value.
 */
export interface ProfileField<TData extends ProfileData = ProfileData> {
	/** Identity of the field, and its key in `changes`. */
	readonly key: string;
	/** The section the field is shown in. Defaults to `info`. */
	readonly section?: string;
	/** Localization key or text. Defaults to the key. It also names the input of the field. */
	readonly label?: string;
	/**
	 * Replaces how the label is shown, e.g. to add a tooltip. Gets the localized `label`, to show or to leave out; the
	 * input keeps `label` as its name, so keep the two consistent.
	 */
	readonly labelComponent?: ComponentType<{
		readonly label: string;
		readonly ctx: ProfileContext<TData>;
	}>;
	readonly order?: number;
	/** Defaults to the key used as path, e.g. `"additionalProperties.locale"` or `"hr.manager"`. */
	readonly value?: ValueSource<TData>;
	readonly visible?: Visibility<TData>;
	/** Whether the field becomes an input in in-app mode. Defaults to `false`. */
	readonly editable?: Visibility<TData>;
	/** Defaults to `text`. */
	readonly input?: InputType;
	/**
	 * The choices of the built-in `select`, `radio` and `checkbox-group` inputs. A static list also gives the labels
	 * of the values in read mode; a loader runs only in edit mode, so read mode then shows the values themselves. An
	 * `editModeComponent` brings its own choices; a loader does not run for it.
	 */
	readonly options?: readonly Option[] | OptionsLoader<TData>;
	/** A section with an error in any changed field cannot be saved. */
	readonly validate?: Validator<TData>;
	/** Replaces the display of the value. */
	readonly readModeComponent?: ComponentType<{
		readonly value: unknown;
		readonly ctx: ProfileContext<TData>;
	}>;
	/**
	 * Replaces the editor in in-app mode. The built-in inputs edit a single value, or an array for `checkbox-group`, so
	 * any other editable field with a structured value, e.g. an object, needs one; without it, the field stays
	 * read-only.
	 *
	 * While a section is edited, it keeps a draft of its editable fields, keyed by field `key` and starting with the
	 * loaded values. The editor shows the field's draft `value` and stores every edit with `setDraftValue`. Save passes
	 * the fields whose draft value differs from the loaded one to `inApp.onSave`; Cancel drops the draft.
	 */
	readonly editModeComponent?: ComponentType<{
		/** The field's value in the draft: the loaded value until the editor sets a new one. */
		readonly value: unknown;
		/**
		 * Sets the field's value in the section's draft and re-runs the section's validators; the editor then gets it as
		 * `value`. It replaces the value as a whole, nothing is merged. On Save, it is the field's entry in the
		 * `changes` of `inApp.onSave`, and `data` has it at the field's `value` path. A changed field is found by
		 * reference: a new array or object counts as a change even with the same content, passing the loaded value back
		 * undoes it.
		 */
		readonly setDraftValue: (value: unknown) => void;
		/** Already localized validation message. */
		readonly error?: string;
		readonly ctx: ProfileContext<TData>;
	}>;
}

/**
 * The configuration of `UaaProfile`. Every property is optional.
 *
 * It is layered on top of the built-in defaults and the metadata of the `userProfile` endpoint, and wins over both.
 * Entries are merged by `id` / `key`, property by property.
 */
export interface ProfileConfig<TData extends ProfileData = ProfileData> {
	/** Where the profile data comes from. Defaults to `userProfileSource()`. */
	readonly dataSource?: ProfileDataSource<TData>;
	/**
	 * Settings of the built-in IDP provider, merged over the metadata `provider` property by property and
	 * `actionUrls` per action name, e.g. `{ openInNewTab: true }` keeps the server's URLs.
	 */
	readonly provider?: ProviderSetting;
	/**
	 * Changes or replaces the built-in provider, e.g. to run an action in the app, to ask the user first, or to support
	 * another IDP. Gets the provider built from the merged settings, to delegate to, the settings themselves, and the
	 * profile context, e.g. for `ctx.unsavedSections`. It runs again whenever the context changes. The provider it
	 * returns becomes `ctx.idp`, so while it runs, `ctx.idp` is not that provider yet; use `builtIn`:
	 *
	 * ```ts
	 * customizeProvider: builtIn => ({
	 *   ...builtIn,
	 *   supportsAction: name => name === "CONFIGURE_TOTP" || builtIn.supportsAction(name),
	 *   startIdpAction: name => (name === "CONFIGURE_TOTP" ? openTotpDialog() : builtIn.startIdpAction(name))
	 * })
	 * ```
	 */
	readonly customizeProvider?: (
		builtIn: IdpProvider,
		setting: ProviderSetting,
		ctx: ProfileContext<TData>
	) => IdpProvider;
	readonly tabs?: readonly ProfileTab<TData>[];
	readonly sections?: readonly ProfileSection<TData>[];
	readonly fields?: readonly ProfileField<TData>[];
	/** Starts without any built-in tab, section or field. */
	readonly replaceDefaults?: boolean;
	/** Controls the active tab, e.g. from the URL. Pair it with `onTabChange`. */
	readonly activeTab?: string;
	readonly onTabChange?: (tabId: string) => void;
	/**
	 * Receives the result of an IDP action when the IDP returns to the profile, e.g. after a Keycloak `UPDATE_PASSWORD`
	 * on OAUTH2, and replaces the built-in message, which the active tab shows for a few seconds. Called once. The app's
	 * login callback keeps the result for the profile with {@link idpActionReturnUrl}.
	 */
	readonly onIdpActionResult?: (result: IdpActionResult) => void;
	/**
	 * Decides whether the browser asks before the page is left while `UaaProfile` is shown, e.g. by a reload, an outside
	 * link or an IDP action: `true` shows the browser's own "Leave site?" dialog, which cannot be changed. Runs in the
	 * browser's `beforeunload` event, so it must answer at once; it may save state synchronously, e.g. into the session
	 * storage. Defaults to asking while `ctx.unsavedSections` is not empty. Safari on iOS shows no dialog.
	 */
	readonly beforeUnload?: (ctx: ProfileContext<TData>) => boolean;
}
