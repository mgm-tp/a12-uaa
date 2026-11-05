/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED “AS IS” AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
import {
	ConnectorLocator,
	RestRequestPayload,
	RestServerConnector
} from "@com.mgmtp.a12.utils/utils-connector";
import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging";

import { CreatedPat, CreatePatRequest, PatTokenView } from "./types.js";

const logger = LoggerFactory.getLogger("UAA/Pat");

/**
 * Default base path of the management endpoints: the controller is mapped under UAA's `context-path`, which defaults to
 * `/`. An application with a context path passes the prefixed value through the component's `basePath` prop.
 *
 * @internal
 */
export const DEFAULT_PAT_BASE_PATH = "pat";

const JSON_CONTENT_TYPE = ["Content-Type", "application/json"];

function connector(): RestServerConnector {
	return ConnectorLocator.getInstance().getServerConnector() as RestServerConnector;
}

async function fetchJson<T>(
	request: RestRequestPayload
): Promise<T | undefined> {
	const serverConnector = connector();
	const baseUrl = serverConnector.getBaseUrl();
	const payload: RestRequestPayload =
		baseUrl.slice(-1) === "/"
			? request
			: { ...request, relativeUrl: `/${request.relativeUrl}` };

	let response: Response;
	try {
		response = await serverConnector.fetchData(payload);
	} catch (caught) {
		throw asError(caught);
	}
	if (!response.ok) {
		throw new Error(await readErrorMessage(response));
	}
	return response.status === 204 ? undefined : ((await response.json()) as T);
}

interface ConnectorErrorRejection {
	readonly status?: number;
	readonly content?: unknown;
}

function asError(caught: unknown): Error {
	if (caught instanceof Error) {
		return caught;
	}
	if (typeof caught !== "object" || caught === null) {
		return new Error(String(caught));
	}
	const rejection = caught as ConnectorErrorRejection;
	const message = messageOf(rejection.content);
	if (message !== undefined) {
		return new Error(message);
	}
	return new Error(
		rejection.status === undefined
			? "The request failed."
			: `The request failed with status ${rejection.status}.`
	);
}

function messageOf(content: unknown): string | undefined {
	if (typeof content === "string" && content.trim() !== "") {
		return content;
	}
	if (typeof content === "object" && content !== null) {
		const message = (content as { readonly message?: unknown }).message;
		if (typeof message === "string" && message.trim() !== "") {
			return message;
		}
	}
	return undefined;
}

async function readErrorMessage(response: Response): Promise<string> {
	try {
		const body = (await response.json()) as { readonly message?: string };
		return body.message ?? response.statusText;
	} catch {
		return response.statusText;
	}
}

/**
 * REST access to the PAT management endpoints. Stateless — every function resolves the connector itself.
 *
 * @internal
 */
export const patRestClient = {
	/**
	 * @param basePath base path of the endpoints
	 * @returns the caller's tokens, expired ones included; the server leaves revoked ones out
	 */
	list: (basePath: string = DEFAULT_PAT_BASE_PATH): Promise<PatTokenView[]> =>
		fetchJson<PatTokenView[]>({
			method: "GET",
			relativeUrl: basePath
		}).then(tokens => tokens ?? []),

	/**
	 * @param request name and requested lifetime
	 * @param basePath base path of the endpoints
	 * @returns the created token — the only time the token string is available
	 */
	create: (
		request: CreatePatRequest,
		basePath: string = DEFAULT_PAT_BASE_PATH
	): Promise<CreatedPat> =>
		fetchJson<CreatedPat>({
			method: "POST",
			relativeUrl: basePath,
			body: JSON.stringify(request),
			customHeaders: [JSON_CONTENT_TYPE],
			extendedData: { sensitiveFields: ["token"] }
		}).then(created => {
			if (!created) {
				throw new Error("The server returned no token.");
			}
			logger.log("Created personal access token", created.tokenId);
			return created;
		}),

	/**
	 * @param tokenId identifier of the token to revoke
	 * @param basePath base path of the endpoints
	 */
	revoke: (
		tokenId: string,
		basePath: string = DEFAULT_PAT_BASE_PATH
	): Promise<void> =>
		fetchJson<void>({
			method: "DELETE",
			relativeUrl: `${basePath}/${encodeURIComponent(tokenId)}`
		}).then(() => undefined)
};
