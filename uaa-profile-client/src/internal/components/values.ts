// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { INPUT_TYPE } from "../constants.js";
import { Option } from "../types.js";

/** Shown for a field without a value. */
export const EMPTY = "–";

export function isEmpty(value: unknown): boolean {
	return value === undefined || value === null || value === "";
}

/** The picked values of a `checkbox-group`: an array as it is, one value as a list of one, nothing as `[]`. */
export function toList(value: unknown): readonly unknown[] {
	if (Array.isArray(value)) {
		return value;
	}
	return isEmpty(value) ? [] : [value];
}

/** Options and values are compared as text, so `1` matches `"1"` and `true` matches `"true"`. */
export function sameOption(option: Option, value: unknown): boolean {
	return String(option.value) === String(value);
}

/**
 * Picks or unpicks one option of a `checkbox-group`. The result lists the picked options in their order, then any
 * value no option knows, so a value the loaded options lack is not lost.
 */
export function toggleOption(
	value: unknown,
	key: string,
	options: readonly Option[]
): unknown[] {
	const picked = toList(value).filter(item => String(item) !== key);
	const wasPicked = picked.length < toList(value).length;
	const option = options.find(candidate => String(candidate.value) === key);
	const next = wasPicked || !option ? picked : [...picked, option.value];
	const known = options
		.filter(candidate => next.some(item => sameOption(candidate, item)))
		.map(candidate => candidate.value);
	const unknown = next.filter(
		item => !options.some(candidate => sameOption(candidate, item))
	);
	return [...known, ...unknown];
}

/**
 * Whether a draft value shows the same as the loaded one, so the field does not count as changed: a `checkbox` treats
 * no value as unticked, a `checkbox-group` compares the picked values regardless of order; all others are the same
 * value.
 */
export function isSameValue(
	input: string | undefined,
	a: unknown,
	b: unknown
): boolean {
	if (input === INPUT_TYPE.CHECKBOX) {
		return Object.is(isEmpty(a) ? false : a, isEmpty(b) ? false : b);
	}
	if (input === INPUT_TYPE.CHECKBOX_GROUP) {
		const left = new Set(toList(a).map(String));
		const right = new Set(toList(b).map(String));
		return left.size === right.size && [...left].every(item => right.has(item));
	}
	return Object.is(a, b);
}
