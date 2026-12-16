// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { Range } from "vscode-languageserver";

export class PropertyCheck {
	private readonly nameProperty: string;
	private readonly valueProperty: string;
	private isUsed: boolean;
	private readonly range: Range;

	constructor(nameProperty: string, valueProperty: string, range: Range) {
		this.nameProperty = nameProperty;
		this.valueProperty = valueProperty;
		this.range = range;
		this.isUsed = false;
	}

	public getNameProperty(): string {
		return this.nameProperty;
	}

	public getValueProperty(): string {
		return this.valueProperty;
	}

	public getRange(): Range {
		return this.range;
	}

	public getIsUsed(): boolean {
		return this.isUsed;
	}

	public setToUsed() {
		this.isUsed = true;
	}
}
