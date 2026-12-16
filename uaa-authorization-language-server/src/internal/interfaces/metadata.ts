// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { Position } from "vscode-json-languageservice";

export interface Path {
	readonly path: string;
}

export interface MetadataType {
	readonly principal?: string;
	readonly A12Models?: string;
	readonly resource?: Path[];
}

export interface JavaClassMetadata {
	readonly className: string | null;
	readonly classNamePosition: Position | null;
	readonly fields: Set<string>;
	readonly methods: Set<string>;
}
