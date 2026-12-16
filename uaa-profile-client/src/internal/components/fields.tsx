// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import * as React from "react";
import { JSX, useEffect, useId, useRef, useState } from "react";

import {
	Checkbox,
	CheckboxGroup,
	Radio,
	Select,
	TextField
} from "@com.mgmtp.a12.widgets/widgets-core";
import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging";

import { INPUT_TYPE } from "../constants.js";
import { PROFILE_KEYS } from "../locale/keys.js";
import { ResolvedField } from "../resolve/resolve.js";
import { Option, ProfileContext, ProfileData } from "../types.js";
import { EMPTY, isEmpty, sameOption, toggleOption, toList } from "./values.js";

const logger = LoggerFactory.getLogger("UAA/Profile");

const KEYS = PROFILE_KEYS.uaaProfile;

function format(
	value: unknown,
	input: string | undefined,
	options: readonly Option[] | undefined,
	localize: (keyOrText: string) => string
): string {
	if (isEmpty(value) || (Array.isArray(value) && value.length === 0)) {
		return EMPTY;
	}
	if (input === INPUT_TYPE.CHECKBOX) {
		return localize(value === true ? KEYS.option.yes : KEYS.option.no);
	}
	const labelOf = (item: unknown): string | undefined => {
		const option = options?.find(candidate => sameOption(candidate, item));
		return option && localize(option.label);
	};
	if (Array.isArray(value)) {
		return value.map(item => labelOf(item) ?? String(item)).join(", ");
	}
	const label = labelOf(value);
	if (label !== undefined) {
		return label;
	}
	if (typeof value === "object") {
		return JSON.stringify(value);
	}
	return String(value);
}

interface FieldProps {
	readonly field: ResolvedField<ProfileData>;
	readonly ctx: ProfileContext<ProfileData>;
	readonly localize: (keyOrText: string) => string;
}

export const FieldValue = ({
	field,
	ctx,
	localize
}: FieldProps): JSX.Element => {
	if (field.readModeComponent) {
		const Custom = field.readModeComponent;
		return <Custom value={field.currentValue} ctx={ctx} />;
	}
	const staticOptions = Array.isArray(field.options)
		? (field.options as readonly Option[])
		: undefined;
	return (
		<>{format(field.currentValue, field.input, staticOptions, localize)}</>
	);
};

function useOptions(
	field: ResolvedField<ProfileData>,
	ctx: ProfileContext<ProfileData>
): readonly Option[] | undefined {
	// a custom editor brings its own choices
	const loader =
		typeof field.options === "function" && field.editModeComponent === undefined
			? field.options
			: undefined;
	const [loaded, setLoaded] = useState<readonly Option[] | undefined>(
		undefined
	);
	// the loader runs once per editing, not again for every new context
	const latest = useRef(ctx);
	useEffect(() => {
		latest.current = ctx;
	});
	const fieldKey = field.key;

	useEffect(() => {
		if (!loader) {
			return undefined;
		}
		const controller = new AbortController();
		loader({ ctx: latest.current, signal: controller.signal })
			.then(options => {
				if (!controller.signal.aborted) {
					setLoaded(options);
				}
			})
			.catch(error => {
				if (!controller.signal.aborted) {
					logger.warn(
						`Options of field ${fieldKey} could not be loaded`,
						error
					);
					setLoaded([]);
				}
			});
		return () => controller.abort();
	}, [loader, fieldKey]);

	return loader ? loaded : (field.options as readonly Option[] | undefined);
}

const HTML_TYPES: Record<string, string> = {
	[INPUT_TYPE.TEXT]: "text",
	[INPUT_TYPE.NUMBER]: "number",
	[INPUT_TYPE.EMAIL]: "email",
	[INPUT_TYPE.TEL]: "tel",
	[INPUT_TYPE.DATE]: "date"
};

interface EditorProps extends FieldProps {
	readonly value: unknown;
	readonly error?: string;
	readonly setDraftValue: (value: unknown) => void;
}

export const FieldEditor = (props: EditorProps): JSX.Element => {
	const { field, value, error, setDraftValue, ctx } = props;
	const options = useOptions(field, ctx);
	// radio buttons of one field share a name, unique per field and editing
	const name = useId();
	const localizedError =
		error === undefined ? undefined : props.localize(error);
	const errorProps = {
		error: localizedError !== undefined,
		errorMessage: localizedError
	};

	if (field.editModeComponent) {
		const Custom = field.editModeComponent;
		return (
			<Custom
				value={value}
				setDraftValue={setDraftValue}
				error={localizedError}
				ctx={ctx}
			/>
		);
	}

	if (field.input === INPUT_TYPE.CHECKBOX) {
		return (
			<Checkbox
				label={field.label}
				hideLabel
				checked={value === true}
				onChange={checked => setDraftValue(checked)}
				{...errorProps}
			/>
		);
	}

	if (field.input === INPUT_TYPE.RADIO) {
		const picked = options?.find(option => sameOption(option, value));
		return (
			<Radio
				label={field.label}
				hideLabel
				name={name}
				value={picked === undefined ? undefined : String(picked.value)}
				onValueChanged={key =>
					setDraftValue(
						options?.find(option => String(option.value) === key)?.value ?? key
					)
				}
				{...errorProps}
			>
				{(options ?? []).map(option => (
					<Radio.Item
						key={String(option.value)}
						label={props.localize(option.label)}
						value={String(option.value)}
					/>
				))}
			</Radio>
		);
	}

	if (field.input === INPUT_TYPE.CHECKBOX_GROUP) {
		const picked = toList(value);
		return (
			<CheckboxGroup
				label={field.label}
				hideLabel
				onValueChanged={key =>
					setDraftValue(toggleOption(value, key, options ?? []))
				}
				{...errorProps}
			>
				{(options ?? []).map(option => (
					<CheckboxGroup.Item
						key={String(option.value)}
						label={props.localize(option.label)}
						value={String(option.value)}
						selected={picked.some(item => sameOption(option, item))}
					/>
				))}
			</CheckboxGroup>
		);
	}

	if (field.input === INPUT_TYPE.SELECT) {
		return (
			<Select
				label={field.label}
				hideLabel
				value={isEmpty(value) ? "" : String(value)}
				items={(options ?? []).map(option => ({
					value: String(option.value),
					label: props.localize(option.label)
				}))}
				onValueChanged={selected =>
					setDraftValue(
						options?.find(option => String(option.value) === selected)?.value ??
							selected
					)
				}
				error={localizedError !== undefined}
				errorMessage={localizedError}
			/>
		);
	}

	return (
		<TextField
			label={field.label}
			hideLabel
			value={isEmpty(value) ? "" : String(value)}
			inputProps={{
				type: HTML_TYPES[field.input ?? INPUT_TYPE.TEXT] ?? "text"
			}}
			onChange={(event: React.ChangeEvent<HTMLInputElement>) => {
				const raw = event.target.value;
				if (field.input === INPUT_TYPE.NUMBER) {
					setDraftValue(raw === "" ? undefined : Number(raw));
				} else {
					setDraftValue(raw);
				}
			}}
			error={localizedError !== undefined}
			errorMessage={localizedError}
		/>
	);
};
