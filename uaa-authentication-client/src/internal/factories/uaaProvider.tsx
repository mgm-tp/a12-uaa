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
 * 1. Open-Source License - EUPL v1.2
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
 * THIS SOFTWARE IS PROVIDED "AS IS" AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
import React, { useState, useEffect, useContext } from "react";
import { Provider, ReactReduxContext } from "react-redux";
import { Store } from "redux";

import { LoggerFactory } from "@com.mgmtp.a12.utils/utils-logging/lib/factory.js";

import { SessionStorageKeys, UaaClient } from "../../index.js";

import { reduxStore, sessionStorage } from "../utils/index.js";
import { TokenManagement } from "../tokenManagement.js";
import {
	AuthenticationType,
	UaaClientConfiguration
} from "../interfaces/index.js";
import { uaaSaga } from "../sagas/uaaSaga.js";

import {
	LdapClient,
	LocalClient,
	OidcClient,
	SamlClient,
	uaaClient
} from "./index.js";

type ProviderProps = {
	store?: Store<unknown>;
	clientConfigure?: UaaClientConfiguration;
	children?: React.ReactNode;
};

// One bootstrap promise per store, so init runs once and every caller awaits
// the same promise (e.g. a StrictMode re-mount reuses it instead of fetching
// again). A failed bootstrap drops its entry so a later mount can retry.
const bootstraps = new WeakMap<Store<unknown>, Promise<void>>();

// Stores whose bootstrap already finished, so a re-render does not flash null
// again for an already-ready store.
const settledStores = new WeakSet<Store<unknown>>();

// Scheduled-but-not-yet-run teardowns. Unmount schedules one instead of running
// it now, so an immediate re-mount of the same store can cancel it.
const pendingTeardowns = new WeakMap<
	Store<unknown>,
	ReturnType<typeof setTimeout>
>();

const restoreSamlAuthentication = async (
	store: Store<unknown>,
	automaticallyLogin: boolean
): Promise<void> => {
	const restoreAfterLogin = sessionStorage.getItem("restoreAfterLogin");
	if (restoreAfterLogin || automaticallyLogin) {
		try {
			await SamlClient.getInstance()?.restoreAuthenticationState(
				store.dispatch
			);
		} finally {
			sessionStorage.removeItem("restoreAfterLogin");
		}
	}
};

// Auto-login from the last used authentication type. Resolves once done so the
// caller can await it before rendering.
const restoreAuthenticationState = async (
	store: Store<unknown>
): Promise<void> => {
	const lastAuthenticateType = sessionStorage.getItem(
		SessionStorageKeys.AUTHENTICATION_TYPE
	);

	if (
		SamlClient.getInstance() &&
		lastAuthenticateType === AuthenticationType.SAML
	) {
		await restoreSamlAuthentication(
			store,
			UaaClient.getSamlConfiguration().automaticallyLogin ?? false
		);
		return;
	}

	if (
		OidcClient.getInstance() &&
		lastAuthenticateType === AuthenticationType.OAUTH2
	) {
		OidcClient.getInstance().initConnector();
		OidcClient.userManager.processAutomaticallyLogin();
		return;
	}

	if (
		lastAuthenticateType === AuthenticationType.LOCAL &&
		UaaClient.getLocalConfiguration().automaticallyLogin
	) {
		LocalClient.getInstance()?.initConnector();
		await LocalClient.getInstance()?.restoreAuthenticationState(
			store.dispatch
		);
		return;
	}

	if (
		lastAuthenticateType === AuthenticationType.ACTIVE_DIRECTORY_LDAP &&
		UaaClient.getLdapConfiguration().automaticallyLogin
	) {
		LdapClient.getInstance()?.initConnector();
		await LdapClient.getInstance()?.restoreAuthenticationState(
			store.dispatch
		);
	}
};

const runBootstrap = async (
	store: Store<unknown>,
	clientConfigure?: UaaClientConfiguration
): Promise<void> => {
	if (clientConfigure) {
		await uaaClient.init(clientConfigure);
	}
	await restoreAuthenticationState(store);
};

/**
 * Sets up UAA for the given store: binds the store, starts the sagas, creates
 * the server connector and restores the login state. Returns a promise that
 * resolves once setup has finished.
 *
 * The setup runs once per store (later calls reuse the same promise), so it is
 * not duplicated under React.StrictMode and the `clientConfigure` is only
 * applied the first time. On failure it logs and still resolves, so the app
 * renders instead of staying blank.
 *
 * Call it before the first render (as an application initial action) when later
 * startup code needs the connector, e.g. A12 Client's
 * `withDataServicesConfiguration`. UaaProvider's own mount is then a no-op.
 */
export const bootstrapUaaAuthentication = (
	store: Store<unknown>,
	clientConfigure?: UaaClientConfiguration
): Promise<void> => {
	UaaClient.setStore(store);
	reduxStore.setStore(store);
	uaaSaga.init();

	let bootstrap = bootstraps.get(store);
	if (!bootstrap) {
		bootstrap = runBootstrap(store, clientConfigure)
			.then(() => {
				settledStores.add(store);
			})
			.catch(error => {
				bootstraps.delete(store);
				LoggerFactory.getLogger("UAA/Bootstrap").error(
					"Failed to initialize UAA authentication.",
					error
				);
			});
		bootstraps.set(store, bootstrap);
	}
	return bootstrap;
};

const teardownUaaAuthentication = (store: Store<unknown>): void => {
	// Drop this store so the next mount sets it up again.
	bootstraps.delete(store);
	settledStores.delete(store);

	// The saga task and token service are shared, not per store. If another store
	// is already active (store swap, or a new provider mounted first), leave them
	// running so we do not kill the active store's services.
	if (reduxStore.getStore() !== store) {
		return;
	}

	if (OidcClient.getInstance()) {
		OidcClient.userManager.unRegisterEvent();
	}
	uaaSaga.task?.cancel();
	TokenManagement.getInstance().stopService();
};

export const UaaProvider: React.FC<ProviderProps> = props => {
	const [initializing, setInitializing] = useState(true);

	const { store: providedStore, clientConfigure, children } = props;

	const contextStore = useContext(ReactReduxContext)?.store as
		| Store<unknown>
		| undefined;

	const store = providedStore ?? contextStore;

	if (!store) {
		throw new Error(
			"UaaProvider needs either a store prop or to be rendered inside a <Provider>."
		);
	}

	useEffect(() => {
		let active = true;
		// Show null only while this store is still setting up; an already ready
		// store should not flash null on a re-render.
		setInitializing(!settledStores.has(store));

		// A re-mount of the same store cancels its pending teardown, so the shared
		// services keep running.
		const scheduledTeardown = pendingTeardowns.get(store);
		if (scheduledTeardown !== undefined) {
			clearTimeout(scheduledTeardown);
			pendingTeardowns.delete(store);
		}

		bootstrapUaaAuthentication(store, clientConfigure).finally(() => {
			if (active) {
				setInitializing(false);
			}
		});

		return () => {
			active = false;
			// Defer teardown so an instant re-mount can cancel it; only a real
			// unmount lets it run.
			const timer = setTimeout(() => {
				pendingTeardowns.delete(store);
				teardownUaaAuthentication(store);
			}, 0);
			pendingTeardowns.set(store, timer);
		};
	}, [store, clientConfigure]);

	if (initializing) {
		return null;
	}

	return providedStore ? (
		<Provider store={store}>{children}</Provider>
	) : (
		<>{children}</>
	);
};
