// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
	JSX,
	ReactNode,
	useCallback,
	useEffect,
	useMemo,
	useRef,
	useState
} from "react";
import { useSelector, useStore } from "react-redux";

import {
	AuthenticationState,
	AuthenticationType,
	UaaClient,
	UaaSelectors
} from "@com.mgmtp.a12.uaa/uaa-authentication-client";
import {
	Button,
	FlyoutMenu,
	Icon,
	MessageBox,
	ProgressIndicator,
	Typography
} from "@com.mgmtp.a12.widgets/widgets-core";

import { userProfileSource } from "../data/sources.js";
import { PROFILE_KEYS } from "../locale/keys.js";
import { useLocalize } from "../locale/localize.js";
import { takeIdpActionResult } from "../providers/actionResult.js";
import { bindProviderStore, noopProvider } from "../providers/providers.js";
import { selectProvider } from "../providers/selectProvider.js";
import {
	ProfileDefaults,
	ResolvedField,
	ResolvedSection,
	ResolvedTab,
	resolveProfile,
	writePath
} from "../resolve/resolve.js";
import { IDP_ACTION, IDP_ACTION_STATUS } from "../constants.js";
import {
	AuthContext,
	IdpActionResult,
	ProfileConfig,
	ProfileContext,
	ProfileData,
	ProfileDataSource,
	ProfileMetadata
} from "../types.js";
import { BUILT_IN } from "./defaults.js";
import { FieldListSection } from "./FieldListSection.js";
import { isSameValue } from "./values.js";
import {
	EditingState,
	ProfileRuntime,
	RuntimeContext,
	SectionContext,
	SectionEditor,
	SectionRuntime,
	useRuntime
} from "./runtime.js";
import {
	Frame,
	Muted,
	SectionBox,
	SectionHeader,
	SectionList,
	SectionTitle,
	TabNotice,
	TabSurface
} from "./styles.js";

const KEYS = PROFILE_KEYS.uaaProfile;

type Writable<T> = { -readonly [K in keyof T]: T[K] };
// joins section ids into one string to compare lists by value; no id contains it
const LIST_SEPARATOR = "\u0000";

/** The `icon` of a tab or section: a string names an icon of the widgets `Icon`, anything else shows as it is. */
function renderIcon(icon: ReactNode): ReactNode {
	if (typeof icon === "string") {
		return icon === "" ? undefined : <Icon>{icon}</Icon>;
	}
	return icon === null || icon === false ? undefined : icon;
}

const DEFAULT_SOURCE = userProfileSource();
const NO_METADATA: ProfileMetadata = {};
// stands in for the data when the first load failed, so the tabs still resolve: without roles, role-gated ones stay hidden
const NO_DATA: ProfileData = { username: "" };

type Edits = Readonly<Record<string, EditingState>>;

function useSafeSelector<T>(selector: (state: never) => T): T | undefined {
	return useSelector((state: never) => {
		try {
			return selector(state);
		} catch {
			return undefined;
		}
	});
}

interface DataState<TData> {
	readonly data?: TData;
	readonly failed: boolean;
	/** The request the state answers; loading while it lags behind the latest request. */
	readonly answered: number;
}

function useProfileData<TData extends ProfileData>(
	config: ProfileConfig<TData>,
	authCtx: AuthContext,
	/** A new login loads again; the user and roles come from the data source, not from the store. */
	authState: AuthenticationState | undefined,
	paused: boolean
): {
	readonly data?: TData;
	readonly loading: boolean;
	readonly failed: boolean;
	readonly reload: () => Promise<void>;
	readonly replace: (data: TData) => void;
} {
	const [request, setRequest] = useState(0);
	const [state, setState] = useState<DataState<TData>>({
		failed: false,
		answered: -1
	});
	const waiting = useRef<(() => void)[]>([]);
	// an inline dataSource in the config must not reload on every render
	const sourceRef = useRef(config.dataSource);
	const pausedRef = useRef(paused);
	useEffect(() => {
		sourceRef.current = config.dataSource;
		pausedRef.current = paused;
	});

	useEffect(() => {
		const controller = new AbortController();
		const source =
			sourceRef.current ??
			(DEFAULT_SOURCE as unknown as ProfileDataSource<TData>);
		const load = async (): Promise<Omit<DataState<TData>, "answered">> => ({
			data: await source.load(authCtx, controller.signal),
			failed: false
		});
		const settle = (
			next: (previous: DataState<TData>) => DataState<TData>
		): void => {
			if (controller.signal.aborted) {
				return;
			}
			setState(next);
			const resolved = waiting.current;
			waiting.current = [];
			resolved.forEach(resolve => resolve());
		};
		load().then(
			loaded => settle(() => ({ ...loaded, answered: request })),
			() =>
				settle(previous => ({ ...previous, failed: true, answered: request }))
		);
		return () => controller.abort();
	}, [authCtx, authState, request]);

	const reload = useCallback(
		() =>
			new Promise<void>(resolve => {
				waiting.current.push(resolve);
				setRequest(previous => previous + 1);
			}),
		[]
	);

	// coming back from the IDP in another tab, or after a while: show what changed there. On OAUTH2 the reload reads from
	// the access token, so renew it first; otherwise the new values show only after the next automatic renew
	useEffect(() => {
		const onVisible = async (): Promise<void> => {
			if (document.visibilityState !== "visible" || pausedRef.current) {
				return;
			}
			if (authCtx.authType === AuthenticationType.OAUTH2) {
				try {
					await UaaClient.getOidcClient().renewToken?.();
				} catch {
					// no valid IDP session to renew: reload with the current token
				}
			}
			reload().catch(() => undefined);
		};
		document.addEventListener("visibilitychange", onVisible);
		return () => document.removeEventListener("visibilitychange", onVisible);
	}, [authCtx, reload]);

	// data returned by onSave rarely carries roles and metadata; the loaded ones stay
	const replace = useCallback(
		(data: TData) =>
			setState(previous => ({
				...previous,
				data: {
					...data,
					roles: data.roles ?? previous.data?.roles,
					metadata: data.metadata ?? previous.data?.metadata
				},
				failed: false
			})),
		[]
	);
	return {
		data: state.data,
		failed: state.failed,
		loading: state.answered !== request,
		reload,
		replace
	};
}

const RESULT_VARIANT = {
	[IDP_ACTION_STATUS.SUCCESS]: "success",
	[IDP_ACTION_STATUS.CANCELLED]: "info",
	[IDP_ACTION_STATUS.ERROR]: "error"
} as const;

/** How long the result of an IDP action stays, unless it is dismissed earlier. */
const RESULT_SHOWN_MS = 8000;

const SUCCESS_MESSAGE: Readonly<Record<string, string>> = {
	[IDP_ACTION.UPDATE_PASSWORD]: KEYS.actionResult.passwordChanged,
	[IDP_ACTION.UPDATE_PROFILE]: KEYS.actionResult.profileUpdated
};

function resultMessage(result: IdpActionResult): string {
	const success =
		result.status === IDP_ACTION_STATUS.SUCCESS && result.action
			? SUCCESS_MESSAGE[result.action]
			: undefined;
	return success ?? KEYS.actionResult[result.status];
}

/** The result of an IDP action the page was opened with: reported once, then shown for a while or until dismissed. */
function useIdpActionResult(
	onIdpActionResult: ProfileConfig["onIdpActionResult"]
): [IdpActionResult | undefined, () => void] {
	const [shown, setShown] = useState<IdpActionResult | undefined>(undefined);
	const handler = useRef(onIdpActionResult);
	const taken = useRef(false);
	useEffect(() => {
		handler.current = onIdpActionResult;
	});
	useEffect(() => {
		// strict mode runs the effect twice, the storage holds the result only once
		if (taken.current) {
			return;
		}
		taken.current = true;
		const result = takeIdpActionResult();
		if (!result) {
			return;
		}
		if (handler.current) {
			handler.current(result);
		} else {
			setShown(result);
		}
	}, []);
	useEffect(() => {
		if (!shown) {
			return undefined;
		}
		const timer = setTimeout(() => setShown(undefined), RESULT_SHOWN_MS);
		return () => clearTimeout(timer);
	}, [shown]);
	return [shown, useCallback(() => setShown(undefined), [])];
}

function findSection<TData extends ProfileData>(
	tabs: readonly ResolvedTab<TData>[],
	sectionId: string
): ResolvedSection<TData> | undefined {
	return tabs
		.flatMap(tab => tab.sections)
		.find(section => section.id === sectionId);
}

function without(edits: Edits, sectionId: string): Edits {
	const { [sectionId]: _dropped, ...rest } = edits;
	return rest;
}

function messageOf(error: unknown, fallback: string): string {
	return error instanceof Error && error.message ? error.message : fallback;
}

function changedFields<TData extends ProfileData>(
	section: ResolvedSection<TData>,
	draft: Readonly<Record<string, unknown>>
): ResolvedField<TData>[] {
	return section.fields.filter(
		field =>
			field.isEditable &&
			!isSameValue(field.input, draft[field.key], field.currentValue)
	);
}

function validateDraft<TData extends ProfileData>(
	section: ResolvedSection<TData>,
	draft: Readonly<Record<string, unknown>>
): Record<string, string> {
	const errors: Record<string, string> = {};
	for (const field of changedFields(section, draft)) {
		const error = field.validate?.(draft[field.key], draft, section.ctx);
		if (error !== undefined) {
			errors[field.key] = error;
		}
	}
	return errors;
}

function applyChanges<TData extends ProfileData>(
	data: TData,
	fields: readonly ResolvedField<TData>[],
	changes: Readonly<Record<string, unknown>>
): TData {
	return fields.reduce((next, field) => {
		const path = field.value ?? field.key;
		return typeof path === "string"
			? (writePath(next, path, changes[field.key]) as TData)
			: next;
	}, data);
}

const SectionView = ({
	section
}: {
	readonly section: ResolvedSection<ProfileData>;
}): JSX.Element => {
	const { editorOf, localize } = useRuntime();
	const sectionRuntime: SectionRuntime = {
		section,
		editor: editorOf(section.id),
		localize
	};
	const Custom = section.component;
	const icon = renderIcon(section.icon);
	const heading = (
		<Typography.Headline level={3} htmlTag="h3">
			{section.label}
		</Typography.Headline>
	);
	return (
		<SectionBox
			aria-label={section.label || undefined}
			data-uaa-profile="section"
			data-section-id={section.id}
			data-edit-mode={section.editMode}
			data-editing={sectionRuntime.editor.editingState ? true : undefined}
		>
			<SectionContext.Provider value={sectionRuntime}>
				{section.label && (
					<SectionHeader data-uaa-profile="section-header">
						{icon === undefined ? (
							heading
						) : (
							<SectionTitle>
								<span data-uaa-profile="section-icon">{icon}</span>
								{heading}
							</SectionTitle>
						)}
					</SectionHeader>
				)}
				{section.description !== undefined && (
					<Muted data-uaa-profile="section-description">
						{section.description}
					</Muted>
				)}
				{Custom ? (
					<Custom ctx={section.ctx} editMode={section.editMode} />
				) : (
					<FieldListSection />
				)}
			</SectionContext.Provider>
		</SectionBox>
	);
};

const TabBody = ({
	tab,
	ctx,
	failure
}: {
	readonly tab: ResolvedTab<ProfileData>;
	readonly ctx: ProfileContext;
	/** Shown in place of the sections when there is no data to show in them. */
	readonly failure?: JSX.Element;
}): JSX.Element => {
	if (tab.component) {
		const Custom = tab.component;
		return <Custom ctx={ctx} />;
	}
	if (failure) {
		return (
			<SectionList>
				<SectionBox>{failure}</SectionBox>
			</SectionList>
		);
	}
	return (
		<SectionList>
			{tab.sections.map(section => (
				<SectionView key={section.id} section={section} />
			))}
		</SectionList>
	);
};

/**
 * The user profile: the user's own data in tabs and sections, plus account actions at the identity provider.
 *
 * Works without configuration inside an application that uses `uaa-authentication-client`, with the data and metadata
 * of the UAA `userProfile` endpoint:
 *
 * ```tsx
 * <UaaProfile />
 * ```
 *
 * Everything else is set through `config`, see {@link ProfileConfig}. The config is a React prop, so changing it
 * re-renders the profile.
 */
export function UaaProfile<TData extends ProfileData = ProfileData>(props: {
	readonly config?: ProfileConfig<TData>;
}): JSX.Element {
	const config = useMemo(
		() => props.config ?? ({} as ProfileConfig<TData>),
		[props.config]
	);
	const localize = useLocalize();

	const store = useStore();
	bindProviderStore(store);

	const authType = useSafeSelector(UaaSelectors.authenticationType as never) as
		| AuthenticationType
		| undefined;
	const authState = useSafeSelector(UaaSelectors.state as never) as
		| AuthenticationState
		| undefined;

	const authCtx = useMemo<AuthContext>(() => ({ authType }), [authType]);

	const [actionResult, dismissActionResult] = useIdpActionResult(
		config.onIdpActionResult as ProfileConfig["onIdpActionResult"]
	);

	const [edits, setEdits] = useState<Edits>({});
	const { data, loading, failed, reload, replace } = useProfileData(
		config,
		authCtx,
		authState,
		Object.keys(edits).length > 0
	);
	const metadata = data?.metadata ?? NO_METADATA;

	const unsavedKey = Object.entries(edits)
		.filter(([, editing]) => editing.changed)
		.map(([id]) => id)
		.join(LIST_SEPARATOR);
	const unsavedSections = useMemo(
		() => (unsavedKey === "" ? [] : unsavedKey.split(LIST_SEPARATOR)),
		[unsavedKey]
	);

	const ctx = useMemo<ProfileContext<TData> | undefined>(() => {
		const known = data ?? (failed ? (NO_DATA as TData) : undefined);
		if (!known) {
			return undefined;
		}
		const roles = known.roles ?? [];
		const roleNames = new Set(roles.map(role => role.name));
		const rightNames = new Set(
			roles.flatMap(role => role.accessRights ?? []).map(right => right.name)
		);
		// one object: customizeProvider gets the context, and the provider it returns becomes its idp
		const context: Writable<ProfileContext<TData>> = {
			authType,
			data: known,
			idp: noopProvider,
			hasRole: name => roleNames.has(name),
			hasAccessRight: name => rightNames.has(name),
			refresh: reload,
			unsavedSections
		};
		context.idp = selectProvider(config, metadata.provider, authType, context);
		return context;
	}, [
		authType,
		config,
		data,
		failed,
		metadata.provider,
		reload,
		unsavedSections
	]);

	// the browser asks before the page is left, e.g. by a reload, an outside link or an IDP action. Without the
	// project's beforeUnload, only while something is unsaved: a beforeunload listener can keep the page out of the
	// browser's back/forward cache
	const beforeUnload = config.beforeUnload;
	useEffect(() => {
		if (!ctx || (!beforeUnload && ctx.unsavedSections.length === 0)) {
			return undefined;
		}
		const onBeforeUnload = (event: BeforeUnloadEvent): void => {
			const ask = beforeUnload
				? beforeUnload(ctx)
				: ctx.unsavedSections.length > 0;
			if (ask) {
				event.preventDefault();
				// older browsers ask only for a returnValue
				event.returnValue = "";
			}
		};
		window.addEventListener("beforeunload", onBeforeUnload);
		return () => window.removeEventListener("beforeunload", onBeforeUnload);
	}, [beforeUnload, ctx]);

	const tabs = useMemo(
		() =>
			ctx
				? resolveProfile<TData>({
						defaults: BUILT_IN as unknown as ProfileDefaults<TData>,
						metadata,
						config,
						ctx,
						localize
					})
				: [],
		[config, ctx, localize, metadata]
	);

	const [ownActiveTab, setOwnActiveTab] = useState<string | undefined>(
		undefined
	);
	const wantedTab = config.activeTab ?? ownActiveTab;
	const activeTab = tabs.find(tab => tab.id === wantedTab) ?? tabs[0];

	const onEditStart = useCallback(
		(sectionId: string) => {
			const section = findSection(tabs, sectionId);
			if (!section) {
				return;
			}
			const draft = Object.fromEntries(
				section.fields
					.filter(field => field.isEditable)
					.map(field => [field.key, field.currentValue])
			);
			setEdits(previous => ({
				...previous,
				[sectionId]: { draft, changed: false, errors: {}, saving: false }
			}));
		},
		[tabs]
	);

	// every changed field is checked again, so a rule that compares fields follows the field it compares with
	const onFieldChange = useCallback(
		(sectionId: string, key: string, value: unknown) => {
			setEdits(previous => {
				const current = previous[sectionId];
				const section = findSection(tabs, sectionId);
				if (!current || !section) {
					return previous;
				}
				const draft = { ...current.draft, [key]: value };
				return {
					...previous,
					[sectionId]: {
						...current,
						draft,
						changed: changedFields(section, draft).length > 0,
						errors: validateDraft(section, draft)
					}
				};
			});
		},
		[tabs]
	);

	const onEditCancel = useCallback(
		(sectionId: string) => setEdits(previous => without(previous, sectionId)),
		[]
	);

	const onEditSave = useCallback(
		(sectionId: string) => {
			const current = edits[sectionId];
			const section = findSection(tabs, sectionId);
			// errors are up to date: onFieldChange validates the whole draft
			if (!current || !section || Object.keys(current.errors).length > 0) {
				return;
			}
			const changed = changedFields(section, current.draft);
			const onSave = section.inApp?.onSave;
			if (!onSave || changed.length === 0) {
				setEdits(previous => without(previous, sectionId));
				return;
			}
			const changes = Object.fromEntries(
				changed.map(field => [field.key, current.draft[field.key]])
			);
			setEdits(previous => ({
				...previous,
				[sectionId]: { ...current, saving: true, saveError: undefined }
			}));
			onSave(
				changes,
				applyChanges(section.ctx.data, changed, changes),
				section.ctx
			)
				.then(async fresh => {
					if (fresh) {
						replace(fresh);
					} else {
						await reload();
					}
					setEdits(previous => without(previous, sectionId));
				})
				.catch(error => {
					const saveError = messageOf(error, KEYS.state.saveFailed);
					setEdits(previous =>
						previous[sectionId]
							? {
									...previous,
									[sectionId]: {
										...previous[sectionId],
										saving: false,
										saveError
									}
								}
							: previous
					);
				});
		},
		[edits, reload, replace, tabs]
	);

	const runtime = useMemo<ProfileRuntime>(
		() => ({
			localize,
			editorOf: (sectionId: string): SectionEditor => ({
				editingState: edits[sectionId],
				onEditStart: () => onEditStart(sectionId),
				onFieldChange: (key, value) => onFieldChange(sectionId, key, value),
				onEditCancel: () => onEditCancel(sectionId),
				onEditSave: () => onEditSave(sectionId)
			})
		}),
		[edits, localize, onEditCancel, onEditSave, onEditStart, onFieldChange]
	);

	if (!ctx) {
		return (
			<Frame data-uaa-profile="root">
				{loading && <ProgressIndicator label={localize(KEYS.state.loading)} />}
			</Frame>
		);
	}

	// without any data the sections have nothing to show; tabs with their own component do not depend on it
	const failure =
		failed && !data ? (
			<MessageBox
				variant="error"
				label={localize(KEYS.state.loadFailed)}
				action={
					<Button
						label={localize(KEYS.action.retry)}
						onClick={() => reload()}
					/>
				}
			/>
		) : undefined;

	const body = activeTab ? (
		<TabSurface data-uaa-profile="tab" data-tab-id={activeTab.id}>
			{actionResult && (
				<TabNotice data-uaa-profile="notice">
					<MessageBox
						variant={RESULT_VARIANT[actionResult.status]}
						label={localize(resultMessage(actionResult))}
						action={
							<Button
								label={localize(KEYS.action.dismiss)}
								onClick={dismissActionResult}
							/>
						}
					/>
				</TabNotice>
			)}
			<TabBody
				tab={activeTab as unknown as ResolvedTab<ProfileData>}
				ctx={ctx as unknown as ProfileContext}
				failure={failure}
			/>
		</TabSurface>
	) : null;

	return (
		<RuntimeContext.Provider value={runtime}>
			<Frame data-uaa-profile="root">
				{failed && data && (
					<MessageBox variant="error" label={localize(KEYS.state.loadFailed)} />
				)}
				{tabs.length > 1 && (
					// the menu only switches the tab: the content below stays in the page's own layout and scrolling
					<FlyoutMenu
						type="horizontal"
						useAs="tabNavigation"
						items={tabs.map(tab => ({
							id: tab.id,
							label: tab.label,
							icon: renderIcon(tab.icon),
							selected: tab.id === activeTab?.id,
							onClick: () => {
								setOwnActiveTab(tab.id);
								config.onTabChange?.(tab.id);
							}
						}))}
					/>
				)}
				{body}
			</Frame>
		</RuntimeContext.Provider>
	);
}
