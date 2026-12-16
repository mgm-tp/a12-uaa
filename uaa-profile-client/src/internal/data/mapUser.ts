// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { ProfileData, ProfileMetadata, ProfileRole } from "../types.js";

function text(value: unknown): string | undefined {
	return typeof value === "string" && value !== "" ? value : undefined;
}

function isObject(value: unknown): value is Record<string, unknown> {
	return typeof value === "object" && value !== null && !Array.isArray(value);
}

/**
 * Turns the `userProfile` response, `{ user, metadata }`, into {@link ProfileData}. The user is whatever the server
 * produced, so only the known keys are read, and leniently.
 */
export function toProfileData(body: unknown): ProfileData {
	const response = isObject(body) ? body : {};
	const user = isObject(response.user) ? response.user : {};
	const username = text(user.username) ?? "";
	const roles = Array.isArray(user.roles)
		? (user.roles as unknown[]).filter(
				(role): role is ProfileRole =>
					isObject(role) && typeof role.name === "string"
			)
		: [];
	return {
		username,
		displayName: text(user.displayName) ?? username,
		firstName: text(user.firstName),
		lastName: text(user.lastName),
		email: text(user.email),
		additionalProperties: isObject(user.additionalProperties)
			? user.additionalProperties
			: {},
		roles,
		metadata: isObject(response.metadata)
			? (response.metadata as ProfileMetadata)
			: undefined
	};
}
