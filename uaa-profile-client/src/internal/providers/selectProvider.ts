// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { AuthenticationType } from "@com.mgmtp.a12.uaa/uaa-authentication-client";

import { PROVIDER_NAME } from "../constants.js";
import {
	IdpProvider,
	ProfileConfig,
	ProfileContext,
	ProfileData,
	ProviderSetting
} from "../types.js";
import {
	keycloakProvider,
	linkProvider,
	noopProvider,
	ProviderOptions
} from "./providers.js";

function definedOnly<T extends object>(value: T | undefined): Partial<T> {
	return Object.fromEntries(
		Object.entries(value ?? {}).filter(([, entry]) => entry !== undefined)
	) as Partial<T>;
}

/** The client settings on top of the metadata, property by property and per action name; `null` removes an action. */
export function mergeProviderSetting(
	metadata: ProviderSetting | undefined,
	config: ProviderSetting | undefined
): ProviderSetting {
	const merged: ProviderSetting = {
		...definedOnly(metadata),
		...definedOnly(config)
	};
	if (!metadata?.actionUrls && !config?.actionUrls) {
		return merged;
	}
	const actionUrls = Object.fromEntries(
		Object.entries({ ...metadata?.actionUrls, ...config?.actionUrls }).filter(
			([, url]) => typeof url === "string"
		)
	) as Record<string, string>;
	return { ...merged, actionUrls };
}

/** The built-in provider of the settings: the named one, else Keycloak on OAUTH2, else none. */
function builtInProvider(
	setting: ProviderSetting,
	authType: AuthenticationType | undefined
): IdpProvider {
	const options: ProviderOptions = {
		actionUrls: setting.actionUrls as Readonly<Record<string, string>>,
		openInNewTab: setting.openInNewTab
	};
	switch (setting.name) {
		case PROVIDER_NAME.NONE:
			return noopProvider;
		case PROVIDER_NAME.LINK:
			return linkProvider(options);
		case PROVIDER_NAME.KEYCLOAK:
			return keycloakProvider(options);
		default:
			return authType === AuthenticationType.OAUTH2
				? keycloakProvider(options)
				: noopProvider;
	}
}

/** The built-in provider of the merged settings, changed or replaced by `customizeProvider` with the profile context. */
export function selectProvider<TData extends ProfileData>(
	config: Pick<ProfileConfig<TData>, "provider" | "customizeProvider">,
	metadata: ProviderSetting | undefined,
	authType: AuthenticationType | undefined,
	ctx: ProfileContext<TData>
): IdpProvider {
	const setting = mergeProviderSetting(metadata, config.provider);
	const builtIn = builtInProvider(setting, authType);
	return config.customizeProvider
		? config.customizeProvider(builtIn, setting, ctx)
		: builtIn;
}
