// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
	CancellationToken,
	LSPErrorCodes,
	ResponseError
} from "vscode-languageserver";

import { RuntimeEnvironment } from "../interfaces/server.js";

/*
 * ===== BEGIN THIRD-PARTY SOURCE: aws-toolkit-vscode (https://github.com/aws/aws-toolkit-vscode),
 * https://github.com/microsoft/vscode-extension-samples/blob/main/lsp-embedded-language-service/server/src/languageModelCache.ts
 * Licensed under the Apache-2.0 License.
 * Copyright Amazon.com, Inc. or its affiliates. All Rights Reserved.
 * SPDX-License-Identifier: Apache-2.0
 *
 * Licensed under the MIT License.
 * Copyright (c) Microsoft Corporation. All rights reserved.
 * Licensed under the MIT License. See License.txt in the project root for license information.
 *
 * Modified by mgm technology partners on [2025-01-09].
 */
export function formatError(message: string, err: any): string {
	if (err instanceof Error) {
		const error = <Error>err;
		return `${message}: ${error.message}
${error.stack}`;
	} else if (typeof err === "string") {
		return `${message}: ${err}`;
	} else if (err) {
		return `${message}: ${err.toString()}`;
	}
	return message;
}

export function runSafeAsync<T>(
	runtime: RuntimeEnvironment,
	func: () => Thenable<T>,
	errorVal: T,
	errorMessage: string,
	token: CancellationToken
): Thenable<T | ResponseError<any>> {
	return new Promise<T | ResponseError<any>>(resolve => {
		runtime.timer.setImmediate(() => {
			if (token.isCancellationRequested) {
				resolve(cancelValue());
				return;
			}
			return func().then(
				result => {
					if (token.isCancellationRequested) {
						resolve(cancelValue());
						return;
					} else {
						resolve(result);
					}
				},
				e => {
					console.error(formatError(errorMessage, e));
					resolve(errorVal);
				}
			);
		});
	});
}

export function runSafe<T, E>(
	runtime: RuntimeEnvironment,
	func: () => T,
	errorVal: T,
	errorMessage: string,
	token: CancellationToken
): Thenable<T | ResponseError<E>> {
	return new Promise<T | ResponseError<E>>(resolve => {
		runtime.timer.setImmediate(() => {
			if (token.isCancellationRequested) {
				resolve(cancelValue());
			} else {
				try {
					const result = func();
					if (token.isCancellationRequested) {
						resolve(cancelValue());
						return;
					} else {
						resolve(result);
					}
				} catch (e) {
					console.error(formatError(errorMessage, e));
					resolve(errorVal);
				}
			}
		});
	});
}

function cancelValue<E>() {
	return new ResponseError<E>(
		LSPErrorCodes.RequestCancelled,
		"Request cancelled"
	);
}
// ===== END THIRD-PARTY SOURCE =====
