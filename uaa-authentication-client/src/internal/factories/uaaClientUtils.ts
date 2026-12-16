// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
	AuthenticationType,
	OidcSelfConfigure,
	SelfConfigure,
	SessionStorageKeys,
	UaaClientConfiguration,
	UaaOidcConfiguration
} from "../interfaces/index.js";
import { sessionStorage } from "../utils/index.js";
import { TokenManagement } from "../tokenManagement.js";

import { SamlClient } from "./saml.js";

/**
 *
 * @param configure
 */
export function reformatSelfConfigure(
	configure: Record<string, unknown>
): SelfConfigure {
	const {
		local,
		activeDirectoryLdap,
		oidc,
		saml,
		tokens,
		applicationBaseUrl,
		uaaBaseUrl
	} = configure;
	let overrideConfig = {};
	if (local) {
		overrideConfig = {
			...overrideConfig,
			local
		};
	}
	if (activeDirectoryLdap) {
		overrideConfig = {
			...overrideConfig,
			activeDirectoryLdap
		};
	}
	if (saml) {
		const { ssoConfiguration, ...res } = saml as Record<string, unknown>;
		overrideConfig = {
			...overrideConfig,
			saml: res
		};
	}
	if (oidc) {
		const { publicClient, tokenType, logoutIdp } = oidc as Record<
			string,
			unknown
		>;
		const {
			ssoConfiguration,
			tokenExchangeRelativeUrl,
			loginRelativeUrl,
			logoutRelativeUrl,
			...res
		} = publicClient as Record<string, unknown>;
		overrideConfig = {
			...overrideConfig,
			oidc: {
				tokenType,
				logoutIdp,
				...res
			}
		};
	}

	return {
		applicationBaseUrl,
		uaaBaseUrl,
		tokens,
		...overrideConfig
	} as SelfConfigure;
}

/**
 *
 * @param config
 * @param type
 */
export function resolveCommonConfig(
	config: UaaClientConfiguration | undefined,
	type?: AuthenticationType
) {
	return {
		serverURL: config?.serverURL,
		serverConnector: config?.serverConnector,
		additionalRequestFilter: config?.additionalRequestFilter,
		additionalResponseFilter: config?.additionalResponseFilter,
		automaticallyLogin:
			config?.automaticallyLogin ?? type === AuthenticationType.OAUTH2
	};
}

/**
 * @param parameter
 */
export function getUrlParameterValue(parameter: string) {
	const currentUrl = window.location.href;
	const url = new URL(currentUrl);
	return url.searchParams.get(parameter);
}

/**
 *
 * @param configuration
 * @param selfConfigure
 */
export function configureClientsAndTokens(
	configuration: UaaClientConfiguration,
	selfConfigure: SelfConfigure
) {
	sessionStorage.setItem(
		SessionStorageKeys.SELF_CONFIGURE,
		JSON.stringify(selfConfigure)
	);
	TokenManagement.getInstance().tokenConfigurations =
		configuration.overrideClientConfigures?.tokens ??
		configuration.offlineSelfConfigure?.tokens ??
		selfConfigure.tokens;
	if (getUrlParameterValue("exchangeAuthorizationCodeToToken")) {
		SamlClient.exchangeAuthorizationCodeToToken();
	}
}

/**
 *
 * @param url
 */
export function normalizeUrl(url: string): string {
	return url.replace(/([^:]\/)\/+/g, "$1");
}

/**
 *
 * @param oidcSelfConfig
 * @param oidcConfiguration
 */
export function validateOidcConfiguration(
	oidcSelfConfig: OidcSelfConfigure | undefined,
	oidcConfiguration: UaaOidcConfiguration | undefined
) {
	/**
	 *
	 */
	function validate(): boolean {
		if (oidcSelfConfig === undefined && oidcConfiguration === undefined) {
			return false;
		}

		if (oidcSelfConfig === undefined) {
			return (
				oidcConfiguration?.authority !== undefined &&
				oidcConfiguration?.redirect_uri !== undefined &&
				oidcConfiguration?.client_id !== undefined
			);
		}
		return true;
	}

	if (!validate()) {
		throw new Error(
			"Please declare all required configurations of OIDC: authority, redirect_uri, client_id"
		);
	}
}
