// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import * as React from "react";
import { JSX, useState } from "react";

import {
	Button,
	Icon,
	MessageBox,
	Tooltip
} from "@com.mgmtp.a12.widgets/widgets-core";

import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging";

import { EDIT_MODE, INPUT_TYPE } from "../constants.js";
import { PROFILE_KEYS } from "../locale/keys.js";
import { AVATAR_FIELD, ResolvedField } from "../resolve/resolve.js";
import { ProfileData } from "../types.js";
import { FieldEditor, FieldValue } from "./fields.js";
import { SectionRuntime, useSection } from "./runtime.js";
import {
	Actions,
	AvatarCircle,
	EditorBox,
	FieldCell,
	Fields,
	Identity,
	Who
} from "./styles.js";

const KEYS = PROFILE_KEYS.uaaProfile;
const logger = LoggerFactory.getLogger("UAA/Profile");

function initials(name: string): string {
	const parts = name.trim().split(/\s+/).filter(Boolean);
	const letters =
		parts.length > 1
			? [parts[0][0], parts[parts.length - 1][0]]
			: [name.slice(0, 2)];
	return letters.join("").toUpperCase();
}

const DefaultAvatar = ({
	picture,
	name
}: {
	readonly picture?: unknown;
	readonly name: string;
}): JSX.Element => (
	<AvatarCircle aria-hidden="true">
		{typeof picture === "string" && picture !== "" ? (
			<img src={picture} alt="" />
		) : (
			initials(name)
		)}
	</AvatarCircle>
);

const IdentityRow = ({
	field,
	runtime
}: {
	readonly field: ResolvedField<ProfileData>;
	readonly runtime: SectionRuntime;
}): JSX.Element => {
	const { section, editor, localize } = runtime;
	const { ctx } = section;
	const editing = editor.editingState;
	const name = ctx.data.displayName ?? ctx.data.username;
	let avatar: React.ReactNode;
	if (editing && field.isEditable) {
		avatar = (
			<FieldEditor
				field={field}
				ctx={ctx}
				localize={localize}
				value={editing.draft[field.key]}
				error={editing.errors[field.key]}
				setDraftValue={value => editor.onFieldChange(field.key, value)}
			/>
		);
	} else if (field.readModeComponent) {
		avatar = <FieldValue field={field} ctx={ctx} localize={localize} />;
	} else {
		avatar = <DefaultAvatar picture={field.currentValue} name={name} />;
	}
	return (
		<Identity data-uaa-profile="identity">
			{avatar}
			<Who>
				<strong>{name}</strong>
				{name !== ctx.data.username && <span>{ctx.data.username}</span>}
			</Who>
		</Identity>
	);
};

/** The button of deep-link mode: runs the section's action, and reports when it could not start. */
function DeepLinkButton({
	runtime
}: {
	readonly runtime: SectionRuntime;
}): JSX.Element | null {
	const { section, localize } = runtime;
	const { ctx, deepLink } = section;
	const [failed, setFailed] = useState(false);
	const [busy, setBusy] = useState(false);
	const action = deepLink?.action;
	if (action === undefined) {
		return null;
	}
	const label = localize(deepLink?.actionButtonLabel ?? KEYS.action.editAtIdp);

	if (!section.actionSupported) {
		// a disabled button gets no mouse events in every browser, so the wrapper carries the hint
		return (
			<Actions data-uaa-profile="actions">
				<Tooltip text={localize(KEYS.state.actionNotSupported)}>
					<span data-uaa-profile="action-not-supported">
						<Button
							secondary
							icon={<Icon>open_in_new</Icon>}
							label={label}
							disabled
						/>
					</span>
				</Tooltip>
			</Actions>
		);
	}

	const run = (): void => {
		setFailed(false);
		setBusy(true);
		const started =
			typeof action === "string" ? ctx.idp.startIdpAction(action) : action(ctx);
		started
			.catch(error => {
				logger.warn(`Section ${section.id} could not run its action`, error);
				setFailed(true);
			})
			.finally(() => setBusy(false));
	};

	return (
		<>
			<Actions data-uaa-profile="actions">
				<Button
					secondary
					icon={<Icon>open_in_new</Icon>}
					label={label}
					disabled={busy}
					onClick={run}
				/>
			</Actions>
			{failed && (
				<MessageBox variant="error" label={localize(KEYS.state.actionFailed)} />
			)}
		</>
	);
}

function SectionActions({
	runtime
}: {
	readonly runtime: SectionRuntime;
}): JSX.Element | null {
	const { section, editor, localize } = runtime;
	const { inApp } = section;
	const editing = editor.editingState;
	if (editing) {
		return (
			<Actions data-uaa-profile="actions">
				<Button
					primary
					label={localize(inApp?.saveButtonLabel ?? KEYS.action.save)}
					disabled={editing.saving}
					onClick={editor.onEditSave}
				/>
				<Button
					label={localize(inApp?.cancelButtonLabel ?? KEYS.action.cancel)}
					disabled={editing.saving}
					onClick={editor.onEditCancel}
				/>
			</Actions>
		);
	}
	if (section.editMode === EDIT_MODE.IN_APP && section.canEdit) {
		return (
			<Actions data-uaa-profile="actions">
				<Button
					secondary
					icon={<Icon>edit</Icon>}
					label={localize(inApp?.startEditingButtonLabel ?? KEYS.action.edit)}
					onClick={editor.onEditStart}
				/>
			</Actions>
		);
	}
	if (section.editMode === EDIT_MODE.DEEP_LINK) {
		return <DeepLinkButton runtime={runtime} />;
	}
	return null;
}

/** The default section component: the avatar row, then label and value per field, with the section's buttons. */
export const FieldListSection = (): JSX.Element => {
	const runtime = useSection();
	const { section, editor, localize } = runtime;
	const { ctx } = section;
	const editing = editor.editingState;
	const avatar = section.fields.find(field => field.key === AVATAR_FIELD);
	const rows = section.fields.filter(field => field.key !== AVATAR_FIELD);

	return (
		<>
			{avatar && <IdentityRow field={avatar} runtime={runtime} />}

			{rows.length > 0 && (
				<Fields data-uaa-profile="fields">
					{rows.map(field => {
						const Label = field.labelComponent;
						return (
							<FieldCell
								key={field.key}
								data-uaa-profile="field"
								data-field-key={field.key}
								data-input={field.input ?? INPUT_TYPE.TEXT}
								data-editable={field.isEditable || undefined}
							>
								<dt data-uaa-profile="field-label">
									{Label ? (
										<Label label={field.label} ctx={ctx} />
									) : (
										field.label
									)}
								</dt>
								<dd data-uaa-profile="field-value">
									{editing && field.isEditable ? (
										<EditorBox>
											<FieldEditor
												field={field}
												ctx={ctx}
												localize={localize}
												value={editing.draft[field.key]}
												error={editing.errors[field.key]}
												setDraftValue={value =>
													editor.onFieldChange(field.key, value)
												}
											/>
										</EditorBox>
									) : (
										<FieldValue field={field} ctx={ctx} localize={localize} />
									)}
								</dd>
							</FieldCell>
						);
					})}
				</Fields>
			)}

			{editing?.saveError !== undefined && (
				<MessageBox
					variant="error"
					label={localize(editing.saveError)}
					focusOnMessage={true}
				/>
			)}

			<SectionActions runtime={runtime} />
		</>
	);
};
