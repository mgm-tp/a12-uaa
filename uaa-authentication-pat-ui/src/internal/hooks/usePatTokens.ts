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
import { useCallback, useEffect, useRef, useState } from "react";

import { DEFAULT_PAT_BASE_PATH, patRestClient } from "../api/patRestClient.js";
import { CreatedPat, CreatePatRequest, PatTokenView } from "../api/types.js";

/**
 * What {@link usePatTokens} returns.
 */
export interface PatTokensState {
	/**
	 * The caller's tokens as the server lists them: expired ones included, revoked ones not. Empty until the first load
	 * finished.
	 */
	readonly tokens: readonly PatTokenView[];
	/** Whether a request is in flight. */
	readonly loading: boolean;
	/** Message of the last failed request, or `undefined`. Cleared when the next request starts. */
	readonly error?: string;
	/** Drops the current error without starting a request, for a UI that shows the message in a dialog. */
	readonly clearError: () => void;
	/** Reloads the list. */
	readonly reload: () => Promise<void>;
	/**
	 * Creates a token and reloads the list. The returned {@link CreatedPat} is the only carrier of the token string; it is
	 * not kept in this state, so a list reload that fails afterwards still resolves with the created token and reports the
	 * reload failure through `error`.
	 */
	readonly create: (request: CreatePatRequest) => Promise<CreatedPat>;
	/** Revokes a token and reloads the list. */
	readonly revoke: (tokenId: string) => Promise<void>;
}

/**
 * Loads and manipulates the current user's personal access tokens.
 *
 * The headless entry point of the package: use it to build an own token screen while keeping the transport, the error
 * handling and the reload semantics of `UaaPatManagement`. It needs no Redux store — state is local to the calling
 * component, and the transport reuses the connector `UaaClient` already registered.
 *
 * @param basePath path of the management endpoints, resolved against the base URL of the registered connector; defaults
 *        to `pat`, without a leading slash
 * @returns list, request state and the three operations
 */
export function usePatTokens(
	basePath: string = DEFAULT_PAT_BASE_PATH
): PatTokensState {
	const [tokens, setTokens] = useState<readonly PatTokenView[]>([]);
	const [loading, setLoading] = useState(false);
	const [error, setError] = useState<string | undefined>(undefined);

	const mounted = useRef(true);
	useEffect(() => {
		mounted.current = true;
		return () => {
			mounted.current = false;
		};
	}, []);

	const run = useCallback(
		async <T>(operation: () => Promise<T>): Promise<T> => {
			if (mounted.current) {
				setLoading(true);
				setError(undefined);
			}
			try {
				return await operation();
			} catch (caught) {
				const message =
					caught instanceof Error ? caught.message : String(caught);
				if (mounted.current) {
					setError(message);
				}
				throw caught;
			} finally {
				if (mounted.current) {
					setLoading(false);
				}
			}
		},
		[]
	);

	const reload = useCallback(async (): Promise<void> => {
		const loaded = await run(() => patRestClient.list(basePath));
		if (mounted.current) {
			setTokens(loaded);
		}
	}, [basePath, run]);

	const create = useCallback(
		async (request: CreatePatRequest): Promise<CreatedPat> => {
			const created = await run(() => patRestClient.create(request, basePath));
			await reload().catch(() => undefined);
			return created;
		},
		[basePath, reload, run]
	);

	const revoke = useCallback(
		async (tokenId: string): Promise<void> => {
			await run(() => patRestClient.revoke(tokenId, basePath));
			await reload();
		},
		[basePath, reload, run]
	);

	useEffect(() => {
		reload().catch(() => undefined);
	}, [reload]);

	const clearError = useCallback((): void => {
		if (mounted.current) {
			setError(undefined);
		}
	}, []);

	return { tokens, loading, error, clearError, reload, create, revoke };
}
