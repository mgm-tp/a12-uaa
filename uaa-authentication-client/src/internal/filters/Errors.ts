// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

/**
 * Error defines exceptional business case when method tries to perform operation (usually create) for the object
 * that already exists in given context.
 *
 * @export
 * @class AlreadyExistsError
 * @augments {Error}
 */
/* tslint:disable:no-any*/
export class NotAuthorizedError extends Error {
	constructor(message?: string) {
		super(`NotAuthorizedError:${message}`);
	}
}
/**
 * @param e
 */
export function isNotAuthorizedError(e: Error): e is NotAuthorizedError {
	const myError: Error = e;
	return (
		Boolean(myError) &&
		Boolean(myError.message) &&
		myError.message.startsWith("NotAuthorizedError:")
	);
}
