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
import * as React from "react";
import { JSX, useContext, useState } from "react";
import { useTheme } from "styled-components";

import {
	BaseColumnType,
	Button,
	ButtonGroup,
	ContentBox,
	ContentBoxElements,
	Icon,
	LayoutGrid,
	MessageBox,
	ModalOverlay,
	Table,
	TextField,
	Typography
} from "@com.mgmtp.a12.widgets/widgets-core";
import {
	localizableFromLocalizationTreeMap,
	LocalizationTree,
	LocalizationTreeMap
} from "@com.mgmtp.a12.utils/utils-localization";
import { LocalizerContext } from "@com.mgmtp.a12.utils/utils-localization-react";

import { DEFAULT_PAT_BASE_PATH } from "../api/patRestClient.js";
import { CreatedPat, PatTokenView } from "../api/types.js";
import { usePatTokens } from "../hooks/usePatTokens.js";
import { PAT_KEYS } from "../locale/index.js";
import { de_DE } from "../locale/internal/de_DE.js";
import { en_US } from "../locale/internal/en_US.js";

const DEFAULT_TRANSLATIONS: LocalizationTreeMap = {
	en: en_US,
	de: de_DE
};

function englishText(key: string): string | undefined {
	const resolved = key
		.split(".")
		.reduce<
			LocalizationTree | string | undefined
		>((node, segment) => (typeof node === "object" && node !== null ? (node[segment] as LocalizationTree | string | undefined) : undefined), en_US);
	return typeof resolved === "string" ? resolved : undefined;
}

/**
 * Props of {@link UaaPatManagement}. Every one of them is optional — the component is meant to work as
 * `<UaaPatManagement />`.
 */
export interface UaaPatManagementProps {
	/** Class name for the outermost element, so the screen can be placed in the application's own layout. */
	readonly className?: string;
	/**
	 * Path of the management endpoints, resolved against the base URL of the connector `UaaClient` registered. Defaults to
	 * `pat`, without a leading slash.
	 *
	 * Only needed when that base URL does not already carry `mgmtp.a12.uaa.authentication.context-path` - the endpoints
	 * sit under it, exactly like the framework endpoints of `uaa-authentication-client`. Pass
	 * `<context-path>/pat` in that case.
	 */
	readonly basePath?: string;
	/** Renders instead of the built-in title. Pass `null` to omit the title entirely. */
	readonly title?: React.ReactNode;
	/**
	 * Whether a token may be created without an expiry — set it to the value of the server side
	 * `mgmtp.a12.uaa.authentication.pat.allow-non-expiring`, which no endpoint exposes.
	 *
	 * With `true` the create dialog accepts an empty lifetime and states that the token never expires. With `false` (the
	 * default) the lifetime is mandatory, so the user never gets a token whose validity they did not see.
	 */
	readonly allowNonExpiring?: boolean;
	/**
	 * Lifetime in days the create dialog starts with. Set it to the project's
	 * `mgmtp.a12.uaa.authentication.pat.default-lifetime` to offer users the same default the server would apply; the user
	 * can overwrite it, and the server validates the result against its own policies either way.
	 */
	readonly defaultLifetimeDays?: number;
	/** Called whenever a request failed, in addition to the message the component displays itself. */
	readonly onError?: (message: string) => void;
	/**
	 * Called once with the created token, for an application that adds its own handling — a download, for example. The
	 * token is not retrievable later.
	 */
	readonly onCreated?: (created: CreatedPat) => void;
}

type LifetimeError = "invalid" | "required";

interface CreateFormState {
	readonly name: string;
	readonly lifetime: string;
	readonly nameError: boolean;
	readonly lifetimeError?: LifetimeError;
}

const EMPTY_FORM: CreateFormState = {
	name: "",
	lifetime: "",
	nameError: false
};

const FullRow = ({ children }: { children: React.ReactNode }): JSX.Element => (
	<LayoutGrid.Row>
		<LayoutGrid.Column size={{ lg: 12 }}>{children}</LayoutGrid.Column>
	</LayoutGrid.Row>
);

const DIALOG_PADDING = "24px";

const DIALOG_FOOTER_STYLE: React.CSSProperties = {
	padding: `2px ${DIALOG_PADDING}`
};

const DIALOG_HEADING_STYLE: React.CSSProperties = {
	paddingLeft: DIALOG_PADDING,
	paddingRight: DIALOG_PADDING
};

const NAME_COLUMN_WIDTH = 2;
const DATE_COLUMN_WIDTH = 1.5;

const CREATE_BUTTON_ROW_STYLE: React.CSSProperties = {
	paddingLeft: "16px"
};

const EMPTY_HINT_STYLE: React.CSSProperties = {
	textAlign: "center",
	fontStyle: "italic",
	opacity: 0.7
};

function useWarningFillStyle(): React.CSSProperties {
	const theme = useTheme() as
		| { colors?: { variant?: { warningColor?: string } } }
		| undefined;
	return {
		backgroundColor: theme?.colors?.variant?.warningColor,
		fontWeight: "bold"
	};
}

function dialogHeading(text: string | undefined): JSX.Element {
	return (
		<ContentBoxElements.Heading style={DIALOG_HEADING_STYLE}>
			<ContentBoxElements.Title text={text} />
		</ContentBoxElements.Heading>
	);
}

function dialogFooter(children: React.ReactNode): JSX.Element {
	return (
		<ContentBoxElements.Footer style={DIALOG_FOOTER_STYLE}>
			<ButtonGroup alignment="right">{children}</ButtonGroup>
		</ContentBoxElements.Footer>
	);
}

/**
 * Self-service screen for personal access tokens: lists the current user's tokens, creates new ones and revokes them.
 *
 * Mounting it needs nothing but an application that already uses `uaa-authentication-client` — no Redux reducer, no
 * saga, no provider of its own:
 *
 * ```tsx
 * <Route path="/settings/tokens" element={<UaaPatManagement />} />
 * ```
 *
 * Server side the application must include `uaa-authentication-pat-management`, which serves the endpoints this screen
 * calls, and have `PERSONAL_ACCESS_TOKEN` among its authentication types.
 *
 * @param props see {@link UaaPatManagementProps}
 */
export const UaaPatManagement = (props: UaaPatManagementProps): JSX.Element => {
	const {
		allowNonExpiring = false,
		basePath = DEFAULT_PAT_BASE_PATH,
		className,
		defaultLifetimeDays,
		onCreated,
		onError
	} = props;
	const { tokens, loading, error, clearError, create, revoke } =
		usePatTokens(basePath);

	const [dialogOpen, setDialogOpen] = useState(false);
	const [form, setForm] = useState<CreateFormState>(EMPTY_FORM);
	const [created, setCreated] = useState<CreatedPat | undefined>(undefined);
	const [copied, setCopied] = useState(false);
	const [pendingRevoke, setPendingRevoke] = useState<PatTokenView | undefined>(
		undefined
	);

	const warningFillStyle = useWarningFillStyle();
	const localizer = useContext(LocalizerContext).localizer;
	const localize = (key: string): string | undefined =>
		localizer(localizableFromLocalizationTreeMap(key, DEFAULT_TRANSLATIONS)) ??
		englishText(key);

	const formatInstant = (value: string | null): string | undefined =>
		value === null ? undefined : new Date(value).toLocaleString();

	const reportError = (caught: unknown): void => {
		const message = caught instanceof Error ? caught.message : String(caught);
		onError?.(message);
	};

	const openDialog = (): void => {
		setForm({
			...EMPTY_FORM,
			lifetime:
				defaultLifetimeDays === undefined ? "" : String(defaultLifetimeDays)
		});
		clearError();
		setDialogOpen(true);
	};

	const closeDialog = (): void => {
		setDialogOpen(false);
		clearError();
	};

	const lifetimeErrorOf = (
		expiresInDays: number | undefined
	): LifetimeError | undefined => {
		if (expiresInDays === undefined) {
			return allowNonExpiring ? undefined : "required";
		}
		return !Number.isInteger(expiresInDays) || expiresInDays < 1
			? "invalid"
			: undefined;
	};

	const submitCreate = (): void => {
		const name = form.name.trim();
		const lifetime = form.lifetime.trim();
		const expiresInDays = lifetime === "" ? undefined : Number(lifetime);
		const lifetimeError = lifetimeErrorOf(expiresInDays);
		if (name === "" || lifetimeError !== undefined) {
			setForm({ ...form, nameError: name === "", lifetimeError });
			return;
		}

		create({ name, expiresInDays })
			.then(newToken => {
				setDialogOpen(false);
				setCopied(false);
				setCreated(newToken);
				onCreated?.(newToken);
			})
			.catch(reportError);
	};

	const confirmRevoke = (): void => {
		if (pendingRevoke === undefined) {
			return;
		}
		const tokenId = pendingRevoke.tokenId;
		setPendingRevoke(undefined);
		revoke(tokenId).catch(reportError);
	};

	const copyToken = (): void => {
		if (!created) {
			return;
		}
		navigator.clipboard
			.writeText(created.token)
			.then(() => setCopied(true))
			.catch(reportError);
	};

	const statusOf = (token: PatTokenView): string | undefined =>
		token.active ? undefined : localize(PAT_KEYS.pat.list.expired);

	const columns: BaseColumnType<PatTokenView>[] = [
		{
			label: localize(PAT_KEYS.pat.list.name),
			fixedWidth: true,
			width: NAME_COLUMN_WIDTH,
			dataGetter: ({ row }) => {
				const status = statusOf(row);
				return status === undefined ? row.name : `${row.name} (${status})`;
			}
		},
		{
			label: localize(PAT_KEYS.pat.list.created),
			fixedWidth: true,
			width: DATE_COLUMN_WIDTH,
			dataGetter: ({ row }) => formatInstant(row.createdAt)
		},
		{
			label: localize(PAT_KEYS.pat.list.expires),
			fixedWidth: true,
			width: DATE_COLUMN_WIDTH,
			dataGetter: ({ row }) =>
				formatInstant(row.expiresAt) ?? localize(PAT_KEYS.pat.list.never)
		},
		{
			label: localize(PAT_KEYS.pat.list.lastUsed),
			fixedWidth: true,
			width: DATE_COLUMN_WIDTH,
			dataGetter: ({ row }) =>
				formatInstant(row.lastUsedAt) ?? localize(PAT_KEYS.pat.list.unused)
		},
		{
			label: "",
			hiddenText: localize(PAT_KEYS.pat.action.revoke),
			actionColumn: true,
			dataGetter: ({ row }) => (
				<Button
					destructive
					disabled={loading}
					onClick={() => setPendingRevoke(row)}
				>
					{localize(PAT_KEYS.pat.action.revoke)}
				</Button>
			)
		}
	];

	return (
		<LayoutGrid.Grid className={className}>
			{props.title === undefined ? (
				<FullRow>
					<Typography.Headline level={2} htmlTag="h2">
						{localize(PAT_KEYS.pat.title)}
					</Typography.Headline>
				</FullRow>
			) : (
				props.title !== null && <FullRow>{props.title}</FullRow>
			)}

			{error !== undefined && !dialogOpen && (
				<FullRow>
					<MessageBox variant="error" label={error} focusOnMessage={true} />
				</FullRow>
			)}

			<FullRow>
				<div style={CREATE_BUTTON_ROW_STYLE}>
					<ButtonGroup>
						<Button
							primary
							disabled={loading}
							icon={<Icon>add</Icon>}
							label={localize(PAT_KEYS.pat.action.openCreate)}
							onClick={openDialog}
						/>
					</ButtonGroup>
				</div>
			</FullRow>

			<FullRow>
				<>
					<Table<PatTokenView>
						columns={columns}
						data={[...tokens]}
						rowKey={({ row }) => row.tokenId}
						disabled={loading}
					/>
					{tokens.length === 0 && !loading && (
						<div style={EMPTY_HINT_STYLE}>
							{localize(PAT_KEYS.pat.list.empty)}
						</div>
					)}
				</>
			</FullRow>

			{dialogOpen && (
				<ModalOverlay
					closeOnEsc={true}
					focusOnOpen={true}
					maxWidth={560}
					onClose={closeDialog}
				>
					<ContentBox
						heading={dialogHeading(localize(PAT_KEYS.pat.create.title))}
						padding={DIALOG_PADDING}
						footer={dialogFooter(
							<>
								<Button destructive onClick={closeDialog}>
									{localize(PAT_KEYS.pat.action.cancel)}
								</Button>
								<Button primary disabled={loading} onClick={submitCreate}>
									{localize(PAT_KEYS.pat.action.create)}
								</Button>
							</>
						)}
					>
						<LayoutGrid.Grid>
							{error !== undefined && (
								<FullRow>
									<MessageBox
										variant="error"
										label={error}
										focusOnMessage={true}
									/>
								</FullRow>
							)}
							<FullRow>
								<TextField
									id="pat-name"
									label={localize(PAT_KEYS.pat.create.name.label)}
									value={form.name}
									error={form.nameError}
									errorMessage={
										form.nameError
											? localize(PAT_KEYS.pat.create.name.error)
											: undefined
									}
									autoFocus
									onChange={event =>
										setForm({
											...form,
											name: event.target.value,
											nameError: false
										})
									}
								/>
							</FullRow>
							<FullRow>
								<TextField
									id="pat-lifetime"
									label={localize(PAT_KEYS.pat.create.lifetime.label)}
									value={form.lifetime}
									helperText={
										allowNonExpiring
											? localize(PAT_KEYS.pat.create.lifetime.hint)
											: undefined
									}
									error={form.lifetimeError !== undefined}
									errorMessage={
										form.lifetimeError === undefined
											? undefined
											: localize(
													form.lifetimeError === "required"
														? PAT_KEYS.pat.create.lifetime.required
														: PAT_KEYS.pat.create.lifetime.error
												)
									}
									inputProps={{
										type: "number",
										min: 1,
										step: 1,
										required: !allowNonExpiring
									}}
									onChange={event =>
										setForm({
											...form,
											lifetime: event.target.value,
											lifetimeError: undefined
										})
									}
								/>
							</FullRow>
						</LayoutGrid.Grid>
					</ContentBox>
				</ModalOverlay>
			)}

			{created !== undefined && (
				<ModalOverlay
					closeOnEsc={false}
					closeOnOutsideClick={false}
					focusOnOpen={true}
					maxWidth={560}
				>
					<ContentBox
						heading={dialogHeading(localize(PAT_KEYS.pat.created.title))}
						padding={DIALOG_PADDING}
						footer={dialogFooter(
							<Button
								primary
								onClick={() => {
									setCreated(undefined);
									setCopied(false);
								}}
							>
								{localize(PAT_KEYS.pat.action.close)}
							</Button>
						)}
					>
						<LayoutGrid.Grid>
							<FullRow>
								<MessageBox
									variant="warning"
									style={warningFillStyle}
									label={localize(PAT_KEYS.pat.created.warning)}
									focusOnMessage={true}
								/>
							</FullRow>
							<FullRow>
								<TextField
									id="pat-token"
									readonly
									value={created.token}
									label={created.name}
									addonAfter={
										<Button
											secondary
											icon={<Icon>content_copy</Icon>}
											label={localize(PAT_KEYS.pat.action.copy)}
											onClick={copyToken}
										/>
									}
								/>
							</FullRow>
							{copied && (
								<FullRow>
									<MessageBox
										variant="success"
										label={localize(PAT_KEYS.pat.created.copied)}
									/>
								</FullRow>
							)}
						</LayoutGrid.Grid>
					</ContentBox>
				</ModalOverlay>
			)}

			{pendingRevoke !== undefined && (
				<ModalOverlay
					closeOnEsc={true}
					focusOnOpen={true}
					maxWidth={480}
					onClose={() => setPendingRevoke(undefined)}
				>
					<ContentBox
						heading={dialogHeading(localize(PAT_KEYS.pat.revoke.title))}
						padding={DIALOG_PADDING}
						footer={dialogFooter(
							<>
								<Button secondary onClick={() => setPendingRevoke(undefined)}>
									{localize(PAT_KEYS.pat.action.cancel)}
								</Button>
								<Button destructive disabled={loading} onClick={confirmRevoke}>
									{localize(PAT_KEYS.pat.action.revoke)}
								</Button>
							</>
						)}
					>
						<LayoutGrid.Grid>
							<FullRow>
								<MessageBox
									variant="warning"
									style={warningFillStyle}
									label={`${pendingRevoke.name}: ${localize(PAT_KEYS.pat.revoke.warning)}`}
									focusOnMessage={true}
								/>
							</FullRow>
						</LayoutGrid.Grid>
					</ContentBox>
				</ModalOverlay>
			)}
		</LayoutGrid.Grid>
	);
};
