// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { describe, expect, it } from "vitest";

import { AuthenticationType } from "@com.mgmtp.a12.uaa/uaa-authentication-client";

import {
	linkProvider,
	noopProvider
} from "../../src/internal/providers/providers.js";
import {
	ProfileDefaults,
	readPath,
	writePath,
	resolveProfile,
	resolveSectionEditMode
} from "../../src/internal/resolve/resolve.js";
import {
	EditMode,
	ProfileConfig,
	ProfileContext,
	ProfileData,
	ProfileMetadata
} from "../../src/internal/types.js";

const DATA: ProfileData = {
	username: "jnovak",
	displayName: "Jana Novák",
	email: "jana@example.com",
	additionalProperties: { locale: "cs" }
};

const DEFAULTS: ProfileDefaults<ProfileData> = {
	tabs: [{ id: "profile", label: "Profile", order: 100 }],
	sections: [{ id: "info", label: "Info", order: 100 }],
	fields: [
		{ key: "username", order: 100 },
		{ key: "email", order: 500 }
	]
};

function ctxOf(overrides: Partial<ProfileContext> = {}): ProfileContext {
	return {
		authType: AuthenticationType.LOCAL,
		roles: [],
		accessRights: [],
		data: DATA,
		idp: noopProvider,
		hasRole: () => false,
		hasAccessRight: () => false,
		refresh: () => Promise.resolve(),
		unsavedSections: [],
		...overrides
	};
}

function resolve(
	config: ProfileConfig,
	ctx = ctxOf(),
	metadata: ProfileMetadata = {}
) {
	return resolveProfile({
		defaults: DEFAULTS,
		metadata,
		config,
		ctx,
		localize: text => text
	});
}

const keysOf = (tabs: ReturnType<typeof resolve>) =>
	tabs.flatMap(tab =>
		tab.sections.flatMap(section => section.fields.map(field => field.key))
	);

describe("resolveProfile", () => {
	it("returns the built-ins without configuration", () => {
		const tabs = resolve({});
		expect(tabs.map(tab => tab.id)).toEqual(["profile"]);
		expect(keysOf(tabs)).toEqual(["username", "email"]);
		expect(tabs[0].sections[0].fields[1].currentValue).toBe("jana@example.com");
	});

	it("merges a known key property by property and appends new keys", () => {
		const tabs = resolve({
			fields: [
				{ key: "email", order: 50 },
				{ key: "locale", value: "additionalProperties.locale" }
			]
		});
		expect(keysOf(tabs)).toEqual(["email", "username", "locale"]);
		expect(tabs[0].sections[0].fields[2].currentValue).toBe("cs");
	});

	it("lets code win over the metadata", () => {
		const metadata = { fields: { email: { visible: false } } };
		expect(keysOf(resolve({}, ctxOf(), metadata))).toEqual(["username"]);
		expect(
			keysOf(
				resolve(
					{ fields: [{ key: "email", visible: true }] },
					ctxOf(),
					metadata
				)
			)
		).toEqual(["username", "email"]);
	});

	it("gives every section its own edit mode", () => {
		const tabs = resolve(
			{
				sections: [
					{
						id: "work",
						label: "Work",
						inApp: { onSave: () => Promise.resolve() }
					}
				],
				fields: [
					{ key: "email", editable: true },
					{
						key: "phone",
						section: "work",
						editable: true
					}
				]
			},
			ctxOf({ authType: AuthenticationType.LOCAL })
		);
		const [info, work] = tabs[0].sections;
		expect([info.editMode, work.editMode]).toEqual(["read-only", "in-app"]);
		expect(work.fields.map(field => [field.key, field.isEditable])).toEqual([
			["phone", true]
		]);
	});

	it("makes a field editable by its own section's edit mode, not by the one of info", () => {
		const onSave = () => Promise.resolve();
		const tabs = resolve(
			{
				sections: [
					{ id: "info", editMode: "in-app", inApp: { onSave } },
					{ id: "work", editMode: "read-only", inApp: { onSave } }
				],
				fields: [
					{ key: "email", editable: true },
					{ key: "phone", section: "work", editable: true }
				]
			},
			ctxOf({ authType: AuthenticationType.LOCAL })
		);
		const editable = tabs[0].sections.flatMap(section =>
			section.fields.map(field => [field.key, field.isEditable])
		);
		expect(editable).toEqual([
			["username", false],
			["email", true],
			["phone", false]
		]);
	});

	it("evaluates predicates with ctx and hides an entry whose predicate throws", () => {
		const ctx = ctxOf({ hasRole: name => name === "hr" });
		const tabs = resolve(
			{
				fields: [
					{ key: "salary", visible: c => c.hasRole("hr") },
					{
						key: "broken",
						visible: () => {
							throw new Error("boom");
						}
					}
				]
			},
			ctx
		);
		expect(keysOf(tabs)).toEqual(["username", "email", "salary"]);
	});

	it("makes a field editable only in in-app mode inside a section with onSave", () => {
		const fields = [{ key: "email", editable: true }];
		const onSave = () => Promise.resolve();
		const idp = linkProvider({
			actionUrls: { UPDATE_PROFILE: "https://idp/account" }
		});
		const editableIn = (editMode: EditMode, withSave: boolean) =>
			resolve(
				{
					fields,
					sections: [
						{
							id: "info",
							editMode,
							inApp: { onSave: withSave ? onSave : undefined },
							deepLink: { action: "UPDATE_PROFILE" }
						}
					]
				},
				ctxOf({ idp })
			)[0].sections[0].fields.find(field => field.key === "email")?.isEditable;

		expect(editableIn("in-app", false)).toBe(false);
		expect(editableIn("in-app", true)).toBe(true);
		expect(editableIn("deep-link", true)).toBe(false);
	});

	it("keeps a field with a structured value read-only unless it has an editModeComponent", () => {
		const tabs = resolve(
			{
				sections: [
					{
						id: "info",
						editMode: "in-app",
						inApp: { onSave: () => Promise.resolve() }
					}
				],
				fields: [
					{ key: "roles", editable: true },
					{
						key: "tags",
						value: "roles",
						editable: true,
						editModeComponent: () => null
					},
					{ key: "email", editable: true }
				]
			},
			ctxOf({ data: { ...DATA, roles: [{ name: "admin" }] } })
		);
		expect(
			tabs[0].sections[0].fields.map(field => [field.key, field.isEditable])
		).toEqual([
			["username", false],
			["email", true],
			["roles", false],
			["tags", true]
		]);
	});

	it("merges deepLink and inApp property by property, and keeps a section with only a description or a deep-link button", () => {
		const onSave = () => Promise.resolve();
		const tabs = resolveProfile({
			defaults: {
				...DEFAULTS,
				sections: [
					{
						id: "info",
						order: 100,
						deepLink: {
							action: "UPDATE_PROFILE",
							actionButtonLabel: "Built-in"
						}
					},
					{
						id: "password",
						order: 200,
						editMode: "deep-link",
						deepLink: { action: "UPDATE_PASSWORD" }
					}
				]
			},
			metadata: {},
			config: {
				sections: [
					{
						id: "info",
						deepLink: { actionButtonLabel: "Own" },
						inApp: { onSave }
					},
					{ id: "info", inApp: { saveButtonLabel: "Apply" } },
					{ id: "notes", order: 300, description: "Read me" }
				]
			},
			ctx: ctxOf({
				idp: linkProvider({
					actionUrls: { UPDATE_PASSWORD: "https://idp/password" }
				})
			}),
			localize: text => text
		});
		const [info, password, notes] = tabs[0].sections;
		expect(info.deepLink).toEqual({
			action: "UPDATE_PROFILE",
			actionButtonLabel: "Own"
		});
		expect(info.inApp).toEqual({ onSave, saveButtonLabel: "Apply" });
		expect([password.id, password.editMode, password.fields]).toEqual([
			"password",
			"deep-link",
			[]
		]);
		expect([notes.id, notes.description]).toEqual(["notes", "Read me"]);
	});

	it("labels tabs, sections and fields with their id unless told otherwise", () => {
		const tabs = resolve({
			replaceDefaults: true,
			tabs: [{ id: "profile" }],
			sections: [{ id: "info" }, { id: "plain", label: "" }],
			fields: [{ key: "username" }, { key: "email", section: "plain" }]
		});
		expect(tabs[0].label).toBe("profile");
		expect(tabs[0].sections.map(section => section.label)).toEqual([
			"info",
			""
		]);
		expect(tabs[0].sections[0].fields[0].label).toBe("username");
	});

	it("drops fields of unknown sections and hides empty tabs", () => {
		const tabs = resolve({
			tabs: [{ id: "empty", label: "Empty" }],
			fields: [{ key: "orphan", section: "nowhere" }]
		});
		expect(tabs.map(tab => tab.id)).toEqual(["profile"]);
		expect(keysOf(tabs)).not.toContain("orphan");
	});

	it("starts empty with replaceDefaults", () => {
		const tabs = resolve({
			replaceDefaults: true,
			tabs: [{ id: "profile", label: "Mine" }],
			sections: [{ id: "info" }],
			fields: [{ key: "username" }]
		});
		expect(tabs[0].label).toBe("Mine");
		expect(keysOf(tabs)).toEqual(["username"]);
	});
});

describe("writePath", () => {
	it("copies along the path and leaves the original untouched", () => {
		const data = { a: { b: 1, keep: { x: 1 } }, list: [{ c: 1 }] };
		const next = writePath(
			writePath(data, "a.b", 2),
			"list.0.c",
			3
		) as typeof data;

		expect(next).toEqual({ a: { b: 2, keep: { x: 1 } }, list: [{ c: 3 }] });
		expect(Array.isArray(next.list)).toBe(true);
		expect(next.a.keep).toBe(data.a.keep);
		expect(data).toEqual({ a: { b: 1, keep: { x: 1 } }, list: [{ c: 1 }] });
		expect(writePath(undefined, "x.y", 1)).toEqual({ x: { y: 1 } });
	});
});

describe("resolveSectionEditMode", () => {
	const onSave = () => Promise.resolve();

	it("defaults info to read-only on every auth type, OAUTH2 included", () => {
		const info = { id: "info" };
		expect(
			resolveSectionEditMode(info, AuthenticationType.OAUTH2, undefined)
		).toBe("read-only");
		expect(
			resolveSectionEditMode(info, AuthenticationType.SAML, undefined)
		).toBe("read-only");
	});

	it("takes info from the metadata per auth type, with the section's own setting winning", () => {
		const metadata = { LOCAL: "in-app" as const };
		expect(
			resolveSectionEditMode({ id: "info" }, AuthenticationType.LOCAL, metadata)
		).toBe("in-app");
		expect(
			resolveSectionEditMode(
				{ id: "info", editMode: { LOCAL: "read-only" } },
				AuthenticationType.LOCAL,
				metadata
			)
		).toBe("read-only");
	});

	it("makes other sections in-app with onSave and read-only without, ignoring the info metadata", () => {
		const metadata = { OAUTH2: "deep-link" as const };
		expect(
			resolveSectionEditMode(
				{ id: "work", inApp: { onSave } },
				AuthenticationType.OAUTH2,
				metadata
			)
		).toBe("in-app");
		expect(
			resolveSectionEditMode(
				{ id: "work" },
				AuthenticationType.OAUTH2,
				metadata
			)
		).toBe("read-only");
	});

	it("keeps deep-link with an action, supported or not, and falls back to read-only without one", () => {
		const deepLink = (action: string | (() => Promise<void>) | undefined) =>
			resolveSectionEditMode(
				{ id: "info", editMode: "deep-link", deepLink: { action } },
				AuthenticationType.SAML,
				undefined
			);
		expect(deepLink("UPDATE_PROFILE")).toBe("deep-link");
		expect(deepLink(() => Promise.resolve())).toBe("deep-link");
		expect(deepLink(undefined)).toBe("read-only");
	});
});

describe("actionSupported", () => {
	const withUrl = linkProvider({
		actionUrls: { UPDATE_PROFILE: "https://idp.example.com/account" }
	});
	const sectionWith = (action: string | (() => Promise<void>), idp = withUrl) =>
		resolve(
			{
				sections: [{ id: "info", editMode: "deep-link", deepLink: { action } }]
			},
			ctxOf({ idp })
		)[0].sections[0];

	it("tells whether the provider can run the deep-link action", () => {
		expect(sectionWith("UPDATE_PROFILE").actionSupported).toBe(true);
		expect(sectionWith("UPDATE_PROFILE", noopProvider).actionSupported).toBe(
			false
		);
		expect(sectionWith("UPDATE_PASSWORD").actionSupported).toBe(false);
	});

	it("keeps an unsupported section, still deep-link, so its button can show disabled", () => {
		const section = sectionWith("UPDATE_PASSWORD");
		expect(section.editMode).toBe("deep-link");
	});

	it("counts a function as supported", () => {
		expect(
			sectionWith(() => Promise.resolve(), noopProvider).actionSupported
		).toBe(true);
	});

	it("is false outside deep-link mode", () => {
		const [section] = resolve({
			sections: [{ id: "info", editMode: "read-only" }]
		})[0].sections;
		expect(section.actionSupported).toBe(false);
	});
});
describe("readPath", () => {
	it("reads nested keys and array indexes", () => {
		const data = { hr: { manager: "Petr" }, addresses: [{ city: "Brno" }] };
		expect(readPath(data, "hr.manager")).toBe("Petr");
		expect(readPath(data, "addresses.0.city")).toBe("Brno");
		expect(readPath(data, "hr.missing.deep")).toBeUndefined();
	});
});
