// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { afterEach, describe, expect, it, vi } from "vitest";

import { combineReducers, legacy_createStore as createStore } from "redux";

import {
	AuthenticationState,
	AuthenticationType,
	UaaClient
} from "@com.mgmtp.a12.uaa/uaa-authentication-client";
import { ConnectorLocator } from "@com.mgmtp.a12.utils/utils-connector";

import {
	IdpProvider,
	idpActionReturnUrl,
	ProfileContext,
	ProfileData,
	userProfileSource
} from "../../src/index.js";
import { toProfileData } from "../../src/internal/data/mapUser.js";
import {
	bindProviderStore,
	keycloakProvider,
	linkProvider
} from "../../src/internal/providers/providers.js";
import {
	mergeProviderSetting,
	selectProvider
} from "../../src/internal/providers/selectProvider.js";

// the user as the currentUser endpoint returns it with the principal extension
const RESPONSE = {
	user: {
		username: "jnovak",
		displayName: "Jana Novák",
		firstName: "Jana",
		email: "jana@example.com",
		accountNonLocked: true,
		roles: [
			{ name: "customer", accessRights: [{ name: "read" }] },
			{ name: "admin", accessRights: [{ name: "read" }, { name: "write" }] }
		],
		additionalProperties: { locale: "cs", picture: "/p.png" }
	},
	metadata: { editMode: { LOCAL: "in-app" } }
};

function serve(body: unknown) {
	const fetchData = vi.fn(() =>
		Promise.resolve({
			ok: true,
			status: 200,
			json: () => Promise.resolve(body)
		})
	);
	ConnectorLocator.createInstance({
		getBaseUrl: () => "http://server/",
		fetchData
	} as never);
	return fetchData;
}

const signal = new AbortController().signal;

describe("userProfileSource", () => {
	it("calls the endpoint and reads the user with its roles, and the metadata", async () => {
		const fetchData = serve(RESPONSE);

		const data = await userProfileSource().load({}, signal);

		expect(fetchData).toHaveBeenCalledWith(
			expect.objectContaining({
				method: "GET",
				relativeUrl: "uaa-authentication/userProfile"
			})
		);
		expect(data).toEqual({
			username: "jnovak",
			displayName: "Jana Novák",
			firstName: "Jana",
			lastName: undefined,
			email: "jana@example.com",
			additionalProperties: { locale: "cs", picture: "/p.png" },
			roles: RESPONSE.user.roles,
			metadata: RESPONSE.metadata
		});
	});

	it("resolves a relative URL against the connector's base URL", async () => {
		const fetchData = serve(RESPONSE);
		await userProfileSource({ url: "/api/me" }).load({}, signal);
		const request = fetchData.mock.calls[0][0] as Record<string, unknown>;
		expect(request.relativeUrl).toBe("/api/me");
		expect(request.runtimeBaseUrl).toBeUndefined();
		expect(request.extendedData).toEqual({ unAuthorizeRequest: false });
	});

	it("treats only a URL with a scheme as full", async () => {
		const fetchData = serve(RESPONSE);
		await userProfileSource({ url: "localhost:8080/api/me" }).load({}, signal);
		expect(fetchData).toHaveBeenCalledWith(
			expect.not.objectContaining({ runtimeBaseUrl: "" })
		);
	});

	it("leaves the UAA authentication out when the source is not authorized", async () => {
		const fetchData = serve(RESPONSE);
		await userProfileSource({
			url: "https://other.example.com/me",
			isAuthorizedSource: false
		}).load({}, signal);
		expect(fetchData).toHaveBeenCalledWith(
			expect.objectContaining({
				relativeUrl: "https://other.example.com/me",
				extendedData: { unAuthorizeRequest: true }
			})
		);
	});

	it("calls a full URL as it is, with its own mapping on top of the default one", async () => {
		const fetchData = serve({
			...RESPONSE,
			hr: { manager: "Petr" }
		});
		interface HrData extends ProfileData {
			readonly manager?: string;
		}

		const data = await userProfileSource<HrData>({
			url: "https://hr.example.com/api/me",
			toProfileData: body => ({
				...toProfileData(body),
				manager: (body as { hr: { manager: string } }).hr.manager
			})
		}).load({ authType: AuthenticationType.OAUTH2 }, signal);

		expect(fetchData).toHaveBeenCalledWith(
			expect.objectContaining({
				relativeUrl: "https://hr.example.com/api/me",
				runtimeBaseUrl: "",
				signal
			})
		);
		expect(data).toMatchObject({
			username: "jnovak",
			manager: "Petr",
			metadata: RESPONSE.metadata
		});
	});
});

describe("linkProvider", () => {
	afterEach(() => vi.unstubAllGlobals());

	it("supports exactly the configured actions and opens them in a new tab with the return URL", async () => {
		const open = vi.fn();
		vi.stubGlobal("location", { href: "http://app/profile" });
		vi.stubGlobal("open", open);
		const provider = linkProvider({
			actionUrls: {
				UPDATE_PROFILE: "https://idp/account?back={returnUrl}",
				UPDATE_PASSWORD: "https://idp/password?back={returnUrl}"
			},
			openInNewTab: true
		});

		expect(provider.supportsAction("UPDATE_PROFILE")).toBe(true);
		expect(provider.supportsAction("UPDATE_PASSWORD")).toBe(true);
		expect(provider.supportsAction("CONFIGURE_TOTP")).toBe(false);

		await provider.startIdpAction("UPDATE_PASSWORD");
		expect(open).toHaveBeenCalledWith(
			"https://idp/password?back=http%3A%2F%2Fapp%2Fprofile",
			"_blank",
			"noopener,noreferrer"
		);
		await provider.startIdpAction("UPDATE_PROFILE");
		expect(open).toHaveBeenLastCalledWith(
			"https://idp/account?back=http%3A%2F%2Fapp%2Fprofile",
			"_blank",
			"noopener,noreferrer"
		);
		await expect(provider.startIdpAction("CONFIGURE_TOTP")).rejects.toThrow();
	});

	it("replaces the current page by default", async () => {
		const assign = vi.fn();
		const open = vi.fn();
		vi.stubGlobal("location", { href: "http://app/profile", assign });
		vi.stubGlobal("open", open);
		const provider = linkProvider({
			actionUrls: { UPDATE_PASSWORD: "https://idp/password" }
		});

		await provider.startIdpAction("UPDATE_PASSWORD");
		expect(assign).toHaveBeenCalledWith("https://idp/password");
		expect(open).not.toHaveBeenCalled();
		expect(provider.supportsAction("UPDATE_PROFILE")).toBe(false);
	});
});

describe("keycloakProvider", () => {
	afterEach(() => {
		vi.restoreAllMocks();
		vi.unstubAllGlobals();
		bindProviderStore(undefined);
	});

	function storeWith(authenticationType: AuthenticationType) {
		const uaa = () => ({
			state: AuthenticationState.AUTHENTICATED,
			authenticationType,
			user: { username: "jnovak" }
		});
		return createStore(combineReducers({ uaa }));
	}

	function onOauth2() {
		const redirectToIdp = vi.fn(() => Promise.resolve());
		vi.spyOn(UaaClient, "getOidcClient").mockReturnValue({
			redirectToIdp
		} as never);
		const store = storeWith(AuthenticationType.OAUTH2);
		bindProviderStore(store);
		return { redirectToIdp, store };
	}

	it("starts an action by redirecting to the IDP, without touching the authentication state", async () => {
		const { redirectToIdp, store } = onOauth2();
		const dispatch = vi.spyOn(store, "dispatch");

		const provider = keycloakProvider();
		expect(provider.supportsAction("UPDATE_PASSWORD")).toBe(true);
		await provider.startIdpAction("UPDATE_PASSWORD");

		expect(redirectToIdp).toHaveBeenCalledWith({
			extraQueryParams: { kc_action: "UPDATE_PASSWORD" },
			state: { returnUrl: window.location.href, idpAction: "UPDATE_PASSWORD" }
		});
		expect(dispatch).not.toHaveBeenCalled();
	});

	it("opens the action's page in a new tab on OAUTH2 with openInNewTab, and runs actions without a page in the current tab", async () => {
		const { redirectToIdp } = onOauth2();
		const open = vi.fn();
		vi.stubGlobal("open", open);
		const actionUrls = { UPDATE_PROFILE: "https://idp/account" };

		await keycloakProvider({ actionUrls }).startIdpAction("UPDATE_PROFILE");
		expect(redirectToIdp).toHaveBeenCalledWith({
			extraQueryParams: { kc_action: "UPDATE_PROFILE" },
			state: { returnUrl: window.location.href, idpAction: "UPDATE_PROFILE" }
		});

		const inNewTab = keycloakProvider({ actionUrls, openInNewTab: true });
		await inNewTab.startIdpAction("UPDATE_PROFILE");
		expect(redirectToIdp).toHaveBeenCalledTimes(1);
		expect(open).toHaveBeenCalledWith(
			"https://idp/account",
			"_blank",
			"noopener,noreferrer"
		);

		await inNewTab.startIdpAction("CONFIGURE_TOTP");
		expect(redirectToIdp).toHaveBeenLastCalledWith(
			expect.objectContaining({
				extraQueryParams: { kc_action: "CONFIGURE_TOTP" }
			})
		);
	});

	it("ends the action once the page starts to leave, also when the user stays and the redirect never settles", async () => {
		const { redirectToIdp } = onOauth2();
		// oidc-client-ts settles its redirect only when the page comes back
		redirectToIdp.mockReturnValue(new Promise<void>(() => undefined));

		const started = keycloakProvider().startIdpAction("UPDATE_PASSWORD");
		window.dispatchEvent(new Event("beforeunload", { cancelable: true }));

		await expect(started).resolves.toBeUndefined();
	});

	it("rejects when the redirect fails before the page leaves", async () => {
		const { redirectToIdp } = onOauth2();
		redirectToIdp.mockReturnValue(Promise.reject(new Error("no metadata")));

		await expect(
			keycloakProvider().startIdpAction("UPDATE_PASSWORD")
		).rejects.toThrow("no metadata");
	});

	it("supports no action outside an OAUTH2 login without action pages", async () => {
		bindProviderStore(storeWith(AuthenticationType.LOCAL));

		const provider = keycloakProvider();
		expect(provider.supportsAction("UPDATE_PASSWORD")).toBe(false);
		expect(provider.supportsAction("UPDATE_PROFILE")).toBe(false);
		await expect(provider.startIdpAction("UPDATE_PASSWORD")).rejects.toThrow();
	});

	it("links to the configured action page outside an OAUTH2 login", async () => {
		const assign = vi.fn();
		vi.stubGlobal("location", { href: "http://app/profile", assign });
		bindProviderStore(storeWith(AuthenticationType.SAML));

		const provider = keycloakProvider({
			actionUrls: { UPDATE_PASSWORD: "https://idp/password?back={returnUrl}" }
		});
		expect(provider.supportsAction("UPDATE_PASSWORD")).toBe(true);
		expect(provider.supportsAction("CONFIGURE_TOTP")).toBe(false);
		await provider.startIdpAction("UPDATE_PASSWORD");

		expect(assign).toHaveBeenCalledWith(
			"https://idp/password?back=http%3A%2F%2Fapp%2Fprofile"
		);
	});

	it("edits the profile in the account console derived from the OIDC settings without an UPDATE_PROFILE page", async () => {
		const assign = vi.fn();
		vi.stubGlobal("location", { href: "http://app/profile", assign });
		vi.spyOn(UaaClient, "getOidcConfiguration").mockReturnValue({
			authority: "https://kc/realms/r/",
			client_id: "app"
		} as never);
		bindProviderStore(storeWith(AuthenticationType.SAML));

		const provider = keycloakProvider();
		expect(provider.supportsAction("UPDATE_PROFILE")).toBe(true);
		await provider.startIdpAction("UPDATE_PROFILE");

		expect(assign).toHaveBeenCalledWith(
			"https://kc/realms/r/account?referrer=app&referrer_uri=http%3A%2F%2Fapp%2Fprofile"
		);
	});

	it("opens its pages in a new tab when told to", async () => {
		const open = vi.fn();
		vi.stubGlobal("open", open);
		bindProviderStore(storeWith(AuthenticationType.SAML));

		const provider = keycloakProvider({
			actionUrls: {
				UPDATE_PROFILE: "https://idp/account",
				UPDATE_PASSWORD: "https://idp/password"
			},
			openInNewTab: true
		});
		await provider.startIdpAction("UPDATE_PASSWORD");
		await provider.startIdpAction("UPDATE_PROFILE");

		expect(open).toHaveBeenCalledWith(
			"https://idp/password",
			"_blank",
			"noopener,noreferrer"
		);
		expect(open).toHaveBeenLastCalledWith(
			"https://idp/account",
			"_blank",
			"noopener,noreferrer"
		);
	});

	it("opens a page in the current tab by default", async () => {
		const assign = vi.fn();
		vi.stubGlobal("location", { href: "http://app/profile", assign });

		await keycloakProvider({
			actionUrls: { UPDATE_PROFILE: "https://idp/account" }
		}).startIdpAction("UPDATE_PROFILE");

		expect(assign).toHaveBeenCalledWith("https://idp/account");
	});
});

describe("idpActionReturnUrl", () => {
	const origin = window.location.origin;

	const stored = () => {
		const value = sessionStorage.getItem("uaa-profile.idpActionResult");
		return value === null ? null : JSON.parse(value);
	};

	afterEach(() => sessionStorage.clear());

	it("returns to the page that started the action as it was, and keeps the result of the callback", () => {
		expect(
			idpActionReturnUrl(
				{
					returnUrl: `${origin}/setting?tab=profile#top`,
					idpAction: "UPDATE_PASSWORD"
				},
				`${origin}/callback?code=1&state=2&kc_action_status=success&kc_action=UPDATE_PASSWORD`
			)
		).toBe("/setting?tab=profile#top");
		expect(stored()).toMatchObject({
			action: "UPDATE_PASSWORD",
			status: "success"
		});
	});

	it("takes the action from the state when the callback does not name it", () => {
		idpActionReturnUrl(
			{ returnUrl: `${origin}/setting`, idpAction: "UPDATE_PASSWORD" },
			`${origin}/callback?code=1&kc_action_status=cancelled`
		);
		expect(stored()).toMatchObject({
			action: "UPDATE_PASSWORD",
			status: "cancelled"
		});
	});

	it("returns the page alone and keeps nothing after an ordinary login", () => {
		expect(
			idpActionReturnUrl(
				{ returnUrl: `${origin}/setting` },
				`${origin}/callback?code=1`
			)
		).toBe("/setting");
		expect(stored()).toBeNull();
	});

	it("returns nothing without a return URL or for another origin", () => {
		expect(idpActionReturnUrl(undefined)).toBeUndefined();
		expect(idpActionReturnUrl({ returnUrl: 42 })).toBeUndefined();
		expect(
			idpActionReturnUrl({ returnUrl: "https://evil.example.com/" })
		).toBeUndefined();
	});
});

describe("selectProvider", () => {
	const SERVER = {
		name: "link",
		actionUrls: {
			UPDATE_PROFILE: "https://idp/account",
			UPDATE_PASSWORD: "https://idp/password",
			UPDATE_EMAIL: "https://idp/email"
		}
	} as const;

	it("merges the client settings over the metadata, property by property and per action", () => {
		expect(
			mergeProviderSetting(SERVER, {
				name: undefined,
				openInNewTab: false,
				actionUrls: {
					CONFIGURE_TOTP: "https://idp/totp",
					UPDATE_EMAIL: null
				}
			})
		).toEqual({
			name: "link",
			openInNewTab: false,
			actionUrls: {
				UPDATE_PROFILE: "https://idp/account",
				UPDATE_PASSWORD: "https://idp/password",
				CONFIGURE_TOTP: "https://idp/totp"
			}
		});
		expect(mergeProviderSetting(undefined, undefined)).toEqual({});
	});

	// selectProvider only hands it to customizeProvider
	const CTX = { unsavedSections: [] } as unknown as ProfileContext;

	it("builds the built-in provider of the merged settings", async () => {
		const assign = vi.fn();
		vi.stubGlobal("location", { href: "http://app/profile", assign });
		const provider = selectProvider(
			{ provider: { openInNewTab: false } },
			SERVER,
			AuthenticationType.LOCAL,
			CTX
		);
		expect(provider.id).toBe("link");
		await provider.startIdpAction("UPDATE_PROFILE");
		expect(assign).toHaveBeenCalledWith("https://idp/account");
		vi.unstubAllGlobals();
		expect(provider.supportsAction("UPDATE_EMAIL")).toBe(true);

		expect(
			selectProvider({}, undefined, AuthenticationType.OAUTH2, CTX).id
		).toBe("keycloak");
		expect(
			selectProvider({}, undefined, AuthenticationType.LOCAL, CTX).id
		).toBe("none");
	});

	it("lets customizeProvider change the built-in provider, with the merged settings and the profile context", () => {
		const customizeProvider = vi.fn((builtIn: IdpProvider) => ({
			...builtIn,
			supportsAction: (name: string) =>
				name === "CONFIGURE_TOTP" || builtIn.supportsAction(name)
		}));

		const provider = selectProvider(
			{
				provider: { openInNewTab: false, actionUrls: { UPDATE_PROFILE: null } },
				customizeProvider
			},
			SERVER,
			AuthenticationType.LOCAL,
			CTX
		);

		expect(customizeProvider).toHaveBeenCalledWith(
			expect.objectContaining({ id: "link" }),
			expect.objectContaining({ name: "link", openInNewTab: false }),
			CTX
		);
		expect(provider.supportsAction("CONFIGURE_TOTP")).toBe(true);
		expect(provider.supportsAction("UPDATE_PASSWORD")).toBe(true);
		expect(provider.supportsAction("UPDATE_PROFILE")).toBe(false);
	});
});
