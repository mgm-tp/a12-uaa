// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { createContext, useContext } from "react";

import { ResolvedSection } from "../resolve/resolve.js";
import { ProfileData } from "../types.js";

/** The edit of one section. */
export interface EditingState {
	readonly draft: Readonly<Record<string, unknown>>;
	/** Whether a field of the draft differs from the loaded value. */
	readonly changed: boolean;
	/** Unlocalized validation messages by field key. */
	readonly errors: Readonly<Record<string, string>>;
	readonly saving: boolean;
	readonly saveError?: string;
}

/** Edits one section; every section has its own, so sections are edited and saved independently. */
export interface SectionEditor {
	/** `undefined` while the section is not in edit. */
	readonly editingState?: EditingState;
	readonly onEditStart: () => void;
	readonly onFieldChange: (key: string, value: unknown) => void;
	readonly onEditCancel: () => void;
	readonly onEditSave: () => void;
}

/** What the profile shares with its sections. Not part of the public API. */
export interface ProfileRuntime {
	readonly localize: (keyOrText: string) => string;
	readonly editorOf: (sectionId: string) => SectionEditor;
}

/** What a built-in section renders from. */
export interface SectionRuntime {
	readonly section: ResolvedSection<ProfileData>;
	readonly editor: SectionEditor;
	readonly localize: (keyOrText: string) => string;
}

export const RuntimeContext = createContext<ProfileRuntime | undefined>(
	undefined
);
export const SectionContext = createContext<SectionRuntime | undefined>(
	undefined
);

export function useRuntime(): ProfileRuntime {
	const runtime = useContext(RuntimeContext);
	if (!runtime) {
		throw new Error("Built-in profile sections only render inside UaaProfile");
	}
	return runtime;
}

export function useSection(): SectionRuntime {
	const section = useContext(SectionContext);
	if (!section) {
		throw new Error("Built-in profile sections only render inside UaaProfile");
	}
	return section;
}
