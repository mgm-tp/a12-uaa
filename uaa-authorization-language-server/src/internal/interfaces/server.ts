// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { Disposable } from "vscode-languageserver";

export interface RequestService {
	getContent(uri: string): Promise<string>;
}

export interface RuntimeEnvironment {
	file?: RequestService;
	http?: RequestService;

	configureHttpRequests?(proxy: string | undefined, strictSSL: boolean): void;

	readonly timer: {
		setImmediate(
			callback: (...args: any[]) => void,
			...args: any[]
		): Disposable;
		setTimeout(
			callback: (...args: any[]) => void,
			ms: number,
			...args: any[]
		): Disposable;
	};
}
