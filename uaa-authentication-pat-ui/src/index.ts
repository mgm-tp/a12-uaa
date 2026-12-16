// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

/**
 * Self-service UI for UAA personal access tokens.
 *
 * The package exposes a ready-to-use screen, {@link UaaPatManagement}, and the hook it is built on,
 * {@link usePatTokens}, for applications that prefer their own presentation. Neither needs a Redux store, and both reuse
 * the connector `uaa-authentication-client` already registered.
 *
 * Server side the application needs `uaa-authentication-pat-management` and `PERSONAL_ACCESS_TOKEN` among its
 * authentication types.
 *
 * @packageDocumentation
 */
export { UaaPatManagement } from "./internal/components/UaaPatManagement.js";
export type { UaaPatManagementProps } from "./internal/components/UaaPatManagement.js";

export { usePatTokens } from "./internal/hooks/usePatTokens.js";
export type { PatTokensState } from "./internal/hooks/usePatTokens.js";

export type {
	CreatedPat,
	CreatePatRequest,
	PatTokenView
} from "./internal/api/types.js";

export { PAT_KEYS } from "./internal/locale/index.js";
