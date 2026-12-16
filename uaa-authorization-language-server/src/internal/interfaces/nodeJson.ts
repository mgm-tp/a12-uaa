// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { uinteger } from "vscode-languageserver-types";

export interface ExpressionResult {
	expression: string;
	startIndex: number;
	endIndex: number;
	isCursorInside: boolean;
}

export interface PropertyNodeLocation {
	offset: uinteger;
	lengthText: uinteger;
}

export interface NodeData {
	keys: string[];
	name: string | number | boolean | null | undefined;
}

export interface CompletionField {
	readonly name: string;
	readonly completionLabels: Set<string>;
}
