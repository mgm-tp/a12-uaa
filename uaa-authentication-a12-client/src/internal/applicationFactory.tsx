// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { pipe } from "fp-ts/lib/function.js";
import type { FC, ReactNode } from "react";
import { useStore } from "react-redux";
import { Action } from "redux";

import {
	type A12ApplicationConfig,
	type ApplicationWithConfiguredFeature,
	type RequireFeatures,
	addAdditionalMiddlewares,
	addApplicationBusyTriggers,
	addInitialAction,
	addWrapper,
	setConfigured,
	setApplicationResetTriggers,
	addReducerMap
} from "@com.mgmtp.a12.client/client-core";
import {
	type UaaClientConfiguration,
	UaaActions,
	UaaMiddlewares,
	UaaProvider,
	UaaReducer,
	bootstrapUaaAuthentication
} from "@com.mgmtp.a12.uaa/uaa-authentication-client";

// ============================================================================
// Types
// ============================================================================

/**
 * UAA configuration options for A12 composable applications.
 *
 * @example
 * ```typescript
 * {
 *   uaa: {
 *     configuration: uaaClientConfig,
 *   }
 * }
 * ```
 */
export type UaaConfig = {
	/** UAA client configuration (endpoints, tokens, etc.). */
	readonly configuration: UaaClientConfiguration;
};

// Module augmentation
declare module "@com.mgmtp.a12.client/client-core" {
	interface A12ApplicationConfig {
		readonly uaa?: UaaConfig;
	}
}

/** Application config type that can have UAA configured. */
export type ApplicationWithUaaConfig = RequireFeatures<
	A12ApplicationConfig,
	{ uaa?: never }
>;

// ============================================================================
// Internal helpers
// ============================================================================

const addUaaBusyTriggers = <T extends ApplicationWithUaaConfig>(cfg: T) =>
	addApplicationBusyTriggers({
		start: [
			UaaActions.loggingInLocal,
			UaaActions.loggingInLDAP,
			UaaActions.loggingInOIDC,
			UaaActions.loggingInSAML
		],
		end: [UaaActions.loggedIn, UaaActions.loginFailed]
	})(cfg);

const addUaaResetTriggers = <T extends ApplicationWithUaaConfig>(cfg: T) =>
	setApplicationResetTriggers({
		resetRequested: [UaaActions.logoutRequested],
		resetConfirmed: UaaActions.loggingOut() as unknown as Action,
		reset: [UaaActions.loggedOut]
	})(cfg);

const addUaaMiddlewares = <T extends ApplicationWithUaaConfig>(cfg: T) =>
	addAdditionalMiddlewares(...UaaMiddlewares())(cfg);

const addUaaReducers = <T extends ApplicationWithUaaConfig>(cfg: T) =>
	addReducerMap({ uaa: UaaReducer })(cfg);

// Runs the UAA setup (connector, sagas, restore) as an initial action, i.e.
// before the first render. Initial actions run in registration order, and
// withUaa is composed first, so the connector exists by the time a later
// feature like withDataServicesConfiguration needs it.
const addUaaInitialAction = <T extends ApplicationWithUaaConfig>(cfg: T) => {
	const clientConfigure = cfg.uaa?.configuration;
	return addInitialAction(store =>
		bootstrapUaaAuthentication(store, clientConfigure)
	)(cfg);
};

const addUaaProvider = <T extends ApplicationWithUaaConfig>(cfg: T) => {
	const clientConfigure = cfg.uaa?.configuration;

	const UaaProviderWrapper: FC<{ children?: ReactNode }> = ({ children }) => {
		const store = useStore();

		return (
			<UaaProvider store={store} clientConfigure={clientConfigure}>
				{children}
			</UaaProvider>
		);
	};
	UaaProviderWrapper.displayName = "UaaProviderWrapper";

	return addWrapper(UaaProviderWrapper, "outer")(cfg);
};

// ============================================================================
// Main API
// ============================================================================

/**
 * Adds UAA authentication to an A12 composable application: the reducer,
 * middlewares, busy/reset triggers, the UaaProvider wrapper, and the setup
 * that creates the server connector before the first render.
 *
 * Compose `withUaa` before `withDataServicesConfiguration` (and any other
 * feature whose initial action uses the server connector): UAA creates the
 * connector, so a feature placed before it would run while it does not exist yet.
 *
 * @example
 * ```TypeScript
 * createA12ApplicationSetup(
 *   pipe(
 *     { uaa: { configuration: uaaClientConfig } },
 *     withModel(appModel),
 *     withUaa,
 *     withDataServicesConfiguration,
 *   )
 * );
 * ```
 */
export const withUaa = <T extends ApplicationWithUaaConfig>(
	cfg: T
): ApplicationWithConfiguredFeature<T, "uaa"> =>
	setConfigured<T, "uaa">("uaa")(
		pipe(
			cfg,
			addUaaInitialAction,
			addUaaBusyTriggers,
			addUaaResetTriggers,
			addUaaMiddlewares,
			addUaaReducers,
			addUaaProvider
		)
	);
