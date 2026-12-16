// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { AuthenticationType } from "@com.mgmtp.a12.uaa/uaa-authentication-client";
import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging";

import { BUILT_IN_IDS, EDIT_MODE, INPUT_TYPE } from "../constants.js";
import {
	EditMode,
	EditModeSetting,
	IdpProvider,
	ProfileConfig,
	ProfileContext,
	ProfileData,
	ProfileField,
	ProfileMetadata,
	ProfileSection,
	ProfileTab,
	SectionDeepLink,
	Visibility
} from "../types.js";

const logger = LoggerFactory.getLogger("UAA/Profile");
const warned = new Set<string>();

function warnOnce(message: string): void {
	if (!warned.has(message)) {
		warned.add(message);
		logger.warn(message);
	}
}

export const DEFAULT_TAB = BUILT_IN_IDS.tab.PROFILE;
export const DEFAULT_SECTION = BUILT_IN_IDS.section.INFO;
export const AVATAR_FIELD = BUILT_IN_IDS.field.AVATAR;

export interface ProfileDefaults<TData extends ProfileData> {
	readonly tabs: readonly ProfileTab<TData>[];
	readonly sections: readonly ProfileSection<TData>[];
	readonly fields: readonly ProfileField<TData>[];
}

export interface ResolvedField<
	TData extends ProfileData
> extends ProfileField<TData> {
	readonly label: string;
	readonly currentValue: unknown;
	/** Whether the field's own `editable` asks for an input, regardless of mode and section. */
	readonly wantsEdit: boolean;
	readonly isEditable: boolean;
}

export interface ResolvedSection<
	TData extends ProfileData
> extends ProfileSection<TData> {
	readonly label: string;
	readonly editMode: EditMode;
	/** The profile context, for everything inside the section. */
	readonly ctx: ProfileContext<TData>;
	readonly fields: readonly ResolvedField<TData>[];
	/** Whether the section shows the Edit button. */
	readonly canEdit: boolean;
	/**
	 * In deep-link mode, whether the provider can run the button's action; without, the button shows disabled with a
	 * hint. Always `true` for a function.
	 */
	readonly actionSupported: boolean;
}

export interface ResolvedTab<
	TData extends ProfileData
> extends ProfileTab<TData> {
	readonly label: string;
	readonly sections: readonly ResolvedSection<TData>[];
}

function pickMode(
	setting: EditModeSetting | undefined,
	authType: AuthenticationType | undefined
): EditMode | undefined {
	if (setting === undefined) {
		return undefined;
	}
	if (typeof setting === "string") {
		return setting;
	}
	return authType ? setting[authType] : undefined;
}

/** Whether the deep-link button can run: a function always, an action name when the provider supports it. */
export function canRunDeepLink<TData extends ProfileData>(
	action: SectionDeepLink<TData>["action"],
	provider: IdpProvider
): boolean {
	if (typeof action === "function") {
		return true;
	}
	return action !== undefined && provider.supportsAction(action);
}

/**
 * The section's own setting wins. Otherwise `info` takes the metadata, else read-only; every other section
 * is in-app when it can save and read-only when it cannot. Deep-link without an action is read-only; an action the
 * provider cannot run stays deep-link, its button shows disabled, see {@link canRunDeepLink}.
 */
export function resolveSectionEditMode<TData extends ProfileData>(
	section: Pick<
		ProfileSection<TData>,
		"id" | "editMode" | "inApp" | "deepLink"
	>,
	authType: AuthenticationType | undefined,
	metadataSetting: EditModeSetting | undefined
): EditMode {
	const own = pickMode(section.editMode, authType);
	let mode: EditMode;
	if (own) {
		mode = own;
	} else if (section.id === DEFAULT_SECTION) {
		mode = pickMode(metadataSetting, authType) ?? EDIT_MODE.READ_ONLY;
	} else {
		mode = section.inApp?.onSave ? EDIT_MODE.IN_APP : EDIT_MODE.READ_ONLY;
	}
	if (mode !== EDIT_MODE.DEEP_LINK) {
		return mode;
	}
	if (section.deepLink?.action === undefined) {
		warnOnce(
			`Section ${section.id} is deep-link, but has no deepLink.action; using read-only`
		);
		return EDIT_MODE.READ_ONLY;
	}
	return mode;
}

/** Reads a dot path such as `additionalProperties.locale` or `addresses.0.city`. */
export function readPath(data: unknown, path: string): unknown {
	return path.split(".").reduce<unknown>((node, segment) => {
		if (node === null || node === undefined || typeof node !== "object") {
			return undefined;
		}
		return (node as Record<string, unknown>)[segment];
	}, data);
}

/** Counterpart of {@link readPath}: a copy of `data` with `value` at `path`; `data` itself stays untouched. */
export function writePath(
	data: unknown,
	path: string,
	value: unknown
): unknown {
	const [segment, ...rest] = path.split(".");
	const node =
		typeof data === "object" && data !== null
			? (data as Record<string, unknown>)
			: {};
	const copy: Record<string, unknown> = Array.isArray(node)
		? ([...node] as unknown as Record<string, unknown>)
		: { ...node };
	copy[segment] =
		rest.length === 0 ? value : writePath(node[segment], rest.join("."), value);
	return copy;
}

function withoutUndefined<T extends object>(entry: T | undefined): Partial<T> {
	if (!entry) {
		return {};
	}
	return Object.fromEntries(
		Object.entries(entry).filter(([, value]) => value !== undefined)
	) as Partial<T>;
}

// these objects merge property by property too, so a project can change a label and keep the built-in action
const NESTED_KEYS = new Set(["deepLink", "inApp"]);

function isPlainObject(value: unknown): value is object {
	return typeof value === "object" && value !== null && !Array.isArray(value);
}

/** Later layers win, property by property; `undefined` keeps what is there. */
function mergeLayers<T extends object>(
	layers: readonly (object | undefined)[]
): T {
	const merged: Record<string, unknown> = {};
	for (const layer of layers) {
		for (const [key, value] of Object.entries(withoutUndefined(layer))) {
			const previous = merged[key];
			merged[key] =
				NESTED_KEYS.has(key) && isPlainObject(previous) && isPlainObject(value)
					? { ...previous, ...withoutUndefined(value) }
					: value;
		}
	}
	return merged as T;
}

// Spring may hand over map keys in another case or spelling than the code uses.
function looseId(id: string): string {
	return id.toLowerCase().replace(/[-_]/g, "");
}

/**
 * Merges by identity, property by property: defaults < metadata < code. New ids from code are appended in declaration
 * order; the metadata only tunes ids that exist.
 */
function mergeEntries<T extends object>(
	kind: string,
	idOf: (entry: T) => string,
	defaults: readonly T[],
	overrides: ProfileMetadata["tabs"],
	code: readonly T[] | undefined
): T[] {
	const ids: string[] = [];
	const merged = new Map<string, T>();
	for (const entry of [...defaults, ...(code ?? [])]) {
		const id = idOf(entry);
		if (!merged.has(id)) {
			ids.push(id);
			merged.set(id, { ...entry });
		}
	}
	const overrideById = new Map(
		Object.entries(overrides ?? {}).map(([id, override]) => [
			looseId(id),
			override
		])
	);
	for (const id of ids) {
		const base = defaults.find(entry => idOf(entry) === id);
		const fromCode = (code ?? []).filter(entry => idOf(entry) === id);
		const override = overrideById.get(looseId(id));
		overrideById.delete(looseId(id));
		merged.set(id, mergeLayers<T>([base, override, ...fromCode]));
	}
	for (const unknownId of overrideById.keys()) {
		warnOnce(`Metadata ${kind} "${unknownId}" matches no ${kind}; ignored`);
	}
	return ids.map(id => merged.get(id) as T);
}

function evaluate<TData extends ProfileData>(
	setting: Visibility<TData> | undefined,
	fallback: boolean,
	ctx: ProfileContext<TData>,
	what: string
): boolean {
	if (setting === undefined) {
		return fallback;
	}
	if (typeof setting === "boolean") {
		return setting;
	}
	try {
		return setting(ctx);
	} catch (error) {
		warnOnce(`Predicate of ${what} failed, treated as false: ${String(error)}`);
		return false;
	}
}

const NO_ORDER = Number.MAX_SAFE_INTEGER;

function byOrder<T extends { readonly order?: number }>(
	entries: readonly T[]
): T[] {
	return entries
		.map((entry, index) => ({ entry, index }))
		.sort(
			(a, b) =>
				(a.entry.order ?? NO_ORDER) - (b.entry.order ?? NO_ORDER) ||
				a.index - b.index
		)
		.map(({ entry }) => entry);
}

export interface ResolveInput<TData extends ProfileData> {
	readonly defaults: ProfileDefaults<TData>;
	readonly metadata: ProfileMetadata;
	readonly config: ProfileConfig<TData>;
	readonly ctx: ProfileContext<TData>;
	/** Resolves localization keys of labels and titles. */
	readonly localize: (keyOrText: string) => string;
}

/** A field is editable by its section's edit mode, not by the one of `info`. */
function resolveField<TData extends ProfileData>(
	field: ProfileField<TData>,
	section: ProfileSection<TData>,
	sectionEditMode: EditMode,
	ctx: ProfileContext<TData>,
	localize: (keyOrText: string) => string
): ResolvedField<TData> {
	const value = field.value ?? field.key;
	const currentValue =
		typeof value === "function" ? value(ctx.data) : readPath(ctx.data, value);
	const wantsEdit =
		sectionEditMode === EDIT_MODE.IN_APP &&
		evaluate(field.editable, false, ctx, `field ${field.key}`);
	let isEditable =
		wantsEdit &&
		section.inApp?.onSave !== undefined &&
		section.component === undefined;
	if (isEditable && field.editModeComponent === undefined) {
		if (field.key === AVATAR_FIELD) {
			warnOnce(
				"Field avatar is editable but has no editModeComponent, UAA ships no picker so it stays read-only"
			);
			isEditable = false;
		} else if (
			typeof currentValue === "object" &&
			currentValue !== null &&
			!(
				field.input === INPUT_TYPE.CHECKBOX_GROUP && Array.isArray(currentValue)
			)
		) {
			// the built-in inputs edit one value, or the array of a checkbox-group; anything else would show as
			// "[object Object]" and be saved back as a string
			warnOnce(
				`Field ${field.key} is editable but holds a structured value and has no editModeComponent, so it stays read-only`
			);
			isEditable = false;
		}
	}
	return {
		...field,
		label: localize(field.label ?? field.key),
		currentValue,
		wantsEdit,
		isEditable
	};
}

/** Builds what the profile shows for the current user, from the layered config. Pure. */
export function resolveProfile<TData extends ProfileData>(
	input: ResolveInput<TData>
): ResolvedTab<TData>[] {
	const { config, ctx, metadata } = input;
	const defaults: ProfileDefaults<TData> = config.replaceDefaults
		? { tabs: [], sections: [], fields: [] }
		: input.defaults;

	const tabs = mergeEntries(
		"tab",
		tab => tab.id,
		defaults.tabs,
		metadata.tabs,
		config.tabs
	);
	const sections = mergeEntries(
		"section",
		section => section.id,
		defaults.sections,
		metadata.sections,
		config.sections
	);
	const fields = mergeEntries(
		"field",
		field => field.key,
		defaults.fields,
		metadata.fields,
		config.fields
	);

	const sectionIds = new Set(sections.map(section => section.id));
	for (const field of fields) {
		if (!sectionIds.has(field.section ?? DEFAULT_SECTION)) {
			warnOnce(
				`Field ${field.key} refers to unknown section ${field.section ?? DEFAULT_SECTION}; dropped`
			);
		}
	}
	const tabIds = new Set(tabs.map(tab => tab.id));
	for (const section of sections) {
		if (!tabIds.has(section.tab ?? DEFAULT_TAB)) {
			warnOnce(
				`Section ${section.id} refers to unknown tab ${section.tab ?? DEFAULT_TAB}; dropped`
			);
		}
	}

	const resolvedSections = byOrder(sections)
		.filter(section =>
			evaluate(section.visible, true, ctx, `section ${section.id}`)
		)
		.map((section): ResolvedSection<TData> => {
			const editMode = resolveSectionEditMode(
				section,
				ctx.authType,
				metadata.editMode
			);
			const sectionFields = byOrder(
				fields.filter(
					field => (field.section ?? DEFAULT_SECTION) === section.id
				)
			)
				.filter(field =>
					evaluate(field.visible, true, ctx, `field ${field.key}`)
				)
				.map(field =>
					resolveField(field, section, editMode, ctx, input.localize)
				);
			// isEditable already requires onSave, so ask the fields themselves whether they wanted an input
			if (
				section.component === undefined &&
				section.inApp?.onSave === undefined &&
				sectionFields.some(field => field.wantsEdit)
			) {
				warnOnce(
					`Section ${section.id} has editable fields but no inApp.onSave; it stays read-only`
				);
			}
			return {
				...section,
				label: input.localize(section.label ?? section.id),
				description:
					section.description === undefined
						? undefined
						: input.localize(section.description),
				editMode,
				ctx,
				fields: sectionFields,
				canEdit: sectionFields.some(field => field.isEditable),
				// depends on the login, e.g. Keycloak runs an action without a page only on OAUTH2
				actionSupported:
					editMode === EDIT_MODE.DEEP_LINK &&
					canRunDeepLink(section.deepLink?.action, ctx.idp)
			};
		})
		.filter(
			section =>
				section.component !== undefined ||
				section.fields.length > 0 ||
				section.description !== undefined ||
				section.editMode === EDIT_MODE.DEEP_LINK
		);

	return byOrder(tabs)
		.filter(tab => evaluate(tab.visible, true, ctx, `tab ${tab.id}`))
		.map(
			(tab): ResolvedTab<TData> => ({
				...tab,
				label: input.localize(tab.label ?? tab.id),
				sections: resolvedSections.filter(
					section => (section.tab ?? DEFAULT_TAB) === tab.id
				)
			})
		)
		.filter(tab => tab.component !== undefined || tab.sections.length > 0);
}
