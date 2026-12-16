// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
	ConnectorLocator,
	RestRequestPayload,
	RestServerConnector
} from "@com.mgmtp.a12.utils/utils-connector";

import { ProfileData, ProfileDataSource } from "../types.js";
import { toProfileData } from "./mapUser.js";

const ABSOLUTE_URL = /^[a-z][a-z\d+.-]*:\/\//i;

async function getJson(
	url: string,
	authorized: boolean,
	signal?: AbortSignal
): Promise<unknown> {
	const connector =
		ConnectorLocator.getInstance().getServerConnector() as RestServerConnector;
	const common = {
		method: "GET",
		signal,
		// the UAA request filters skip such a request: no Authorization header, no credentials
		extendedData: { unAuthorizeRequest: !authorized }
	};
	const request: RestRequestPayload = ABSOLUTE_URL.test(url)
		? { ...common, relativeUrl: url, runtimeBaseUrl: "" }
		: {
				...common,
				relativeUrl:
					connector.getBaseUrl().endsWith("/") || url.startsWith("/")
						? url
						: `/${url}`
			};
	const response = await connector.fetchData(request);
	if (!response.ok) {
		throw new Error(`GET ${url} failed with status ${response.status}`);
	}
	return response.json();
}

/** Options of {@link userProfileSource}. */
export interface UserProfileSourceOptions<
	TData extends ProfileData = ProfileData
> {
	/**
	 * The endpoint to load. A relative path is resolved against the base URL of the connector `UaaClient` registered; a
	 * full URL (`https://...`) is called as it is, e.g. a project's own profile API. Either way the request goes through
	 * that connector. Defaults to `uaa-authentication/userProfile`.
	 */
	readonly url?: string;
	/**
	 * Whether the request carries the UAA authentication: the `Authorization` header with the UAA token and, where
	 * configured, the credentials (cookies). Turn it off for an API that must not receive them, e.g. one of another
	 * party. Defaults to `true`.
	 */
	readonly isAuthorizedSource?: boolean;
	/**
	 * Turns the response body into the profile data, replacing the mapping of the UAA `userProfile` response,
	 * `{ user, metadata }`; for another API given by `url`. To add data to the UAA user instead, a project wraps
	 * `userProfileSource().load` in a data source of its own and merges its data into the result.
	 */
	readonly toProfileData?: (body: unknown) => TData;
}

/** The default data source: the UAA `userProfile` endpoint, or another API given by `url` and `toProfileData`. */
export function userProfileSource<TData extends ProfileData = ProfileData>(
	options: UserProfileSourceOptions<TData> = {}
): ProfileDataSource<TData> {
	const url = options.url ?? "uaa-authentication/userProfile";
	const map =
		options.toProfileData ?? (toProfileData as (body: unknown) => TData);
	return {
		load: async (_ctx, signal) =>
			map(await getJson(url, options.isAuthorizedSource ?? true, signal))
	};
}
