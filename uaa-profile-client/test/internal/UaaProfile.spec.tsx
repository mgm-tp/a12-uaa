// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import * as React from "react";
import { afterEach, describe, expect, it, onTestFinished, vi } from "vitest";
import {
	act,
	cleanup,
	fireEvent,
	render,
	screen,
	waitFor
} from "@testing-library/react";
import { Provider } from "react-redux";
import { combineReducers, legacy_createStore as createStore } from "redux";
import { ThemeProvider } from "styled-components";

import {
	AuthenticationState,
	AuthenticationType
} from "@com.mgmtp.a12.uaa/uaa-authentication-client";
import { ConnectorLocator } from "@com.mgmtp.a12.utils/utils-connector";
import { flatTheme } from "@com.mgmtp.a12.widgets/widgets-core";

import {
	IdpProvider,
	idpActionReturnUrl,
	ProfileConfig,
	ProfileContext,
	UaaProfile
} from "../../src/index.js";

interface TabItem {
	readonly id: string;
	readonly label: React.ReactNode;
	readonly icon?: React.ReactNode;
	readonly onClick?: () => void;
}

// the widgets menu moves the tabs that do not fit into a "more" item by their measured width, which jsdom reports as 0;
// a plain list keeps every tab reachable, with what the profile hands to the menu
vi.mock("@com.mgmtp.a12.widgets/widgets-core", async importOriginal => ({
	...(await importOriginal<object>()),
	FlyoutMenu: ({ items }: { readonly items: readonly TabItem[] }) => (
		<nav>
			{items.map(item => (
				<button key={item.id} onClick={item.onClick}>
					{item.icon}
					<span>{item.label}</span>
				</button>
			))}
		</nav>
	)
}));

const USER = {
	username: "jnovak",
	displayName: "Jana Novák",
	firstName: "Jana",
	lastName: "Novák",
	email: "jana@example.com",
	roles: [{ name: "customer", accessRights: [] }]
};

// the userProfile endpoint, answered by a fake connector
function serveUserProfile(response: Record<string, unknown>) {
	const fetchData = vi.fn(() =>
		Promise.resolve({
			ok: true,
			status: 200,
			json: () => Promise.resolve(response)
		})
	);
	ConnectorLocator.createInstance({
		getBaseUrl: () => "http://server/",
		fetchData
	} as never);
	return fetchData;
}

function renderProfile(
	config: ProfileConfig,
	authenticationType = AuthenticationType.LOCAL,
	response: Record<string, unknown> = { user: USER }
) {
	serveUserProfile(response);
	const uaa = () => ({
		state: AuthenticationState.AUTHENTICATED,
		authenticationType,
		user: USER
	});
	const store = createStore(combineReducers({ uaa }));
	return render(
		<Provider store={store}>
			<ThemeProvider theme={flatTheme}>
				<UaaProfile config={config} />
			</ThemeProvider>
		</Provider>
	);
}

describe("UaaProfile", () => {
	afterEach(() => vi.restoreAllMocks());

	it("shows the built-in profile read-only without configuration", async () => {
		renderProfile({});

		await waitFor(() =>
			expect(screen.getByText("General information")).toBeDefined()
		);
		expect(screen.getByText("jana@example.com")).toBeDefined();
		expect(screen.getAllByText("Jana Novák").length).toBeGreaterThan(0);
		expect(screen.queryByText("Edit")).toBeNull();
		// the password section is only for OAUTH2 and SAML logins
		expect(screen.queryByText("Change password")).toBeNull();
	});

	it("edits a section in-app and saves only the changed fields", async () => {
		const onSave = vi.fn((changes: Readonly<Record<string, unknown>>) =>
			Promise.resolve({
				username: "jnovak",
				displayName: "Johanna Novák",
				firstName: String(changes.firstName),
				additionalProperties: {}
			})
		);
		// the edit mode of info comes from the userProfile metadata
		renderProfile(
			{
				sections: [{ id: "info", inApp: { onSave } }],
				fields: [
					{ key: "firstName", editable: true },
					{ key: "lastName", editable: true }
				]
			},
			AuthenticationType.LOCAL,
			{ user: USER, metadata: { editMode: { LOCAL: "in-app" } } }
		);

		fireEvent.click(await screen.findByText("Edit"));
		const firstName = screen.getByDisplayValue("Jana");
		fireEvent.change(firstName, { target: { value: "Johanna" } });
		fireEvent.click(screen.getByText("Save"));

		await waitFor(() =>
			expect(screen.getAllByText("Johanna Novák").length).toBeGreaterThan(0)
		);
		expect(onSave).toHaveBeenCalledTimes(1);
		expect(onSave.mock.calls[0][0]).toEqual({ firstName: "Johanna" });
		// the data copy carries the change, the rest as loaded
		expect(onSave.mock.calls[0][1]).toMatchObject({
			firstName: "Johanna",
			lastName: "Novák",
			email: "jana@example.com"
		});
		expect(screen.queryByText("Save")).toBeNull();
	});

	it("keeps the draft and shows the validation message instead of saving", async () => {
		const onSave = vi.fn(() => Promise.resolve());
		renderProfile({
			sections: [{ id: "info", editMode: "in-app", inApp: { onSave } }],
			fields: [
				{
					key: "email",
					editable: true,
					validate: value =>
						String(value).includes("@") ? undefined : "Not an email"
				}
			]
		});

		fireEvent.click(await screen.findByText("Edit"));
		fireEvent.change(screen.getByDisplayValue("jana@example.com"), {
			target: { value: "nope" }
		});
		fireEvent.click(screen.getByText("Save"));

		expect((await screen.findAllByText("Not an email")).length).toBeGreaterThan(
			0
		);
		expect(onSave).not.toHaveBeenCalled();
		fireEvent.click(screen.getByText("Cancel"));
		await waitFor(() =>
			expect(screen.getByText("jana@example.com")).toBeDefined()
		);
	});

	it("checks changed fields again when a field they compare with changes", async () => {
		const onSave = vi.fn(() => Promise.resolve());
		renderProfile({
			sections: [{ id: "info", editMode: "in-app", inApp: { onSave } }],
			fields: [
				{ key: "firstName", editable: true },
				{
					key: "lastName",
					editable: true,
					validate: (value, draft, ctx) =>
						value === draft.firstName && ctx.data.username === "jnovak"
							? "Must differ from first name"
							: undefined
				}
			]
		});

		fireEvent.click(await screen.findByText("Edit"));
		fireEvent.change(screen.getByDisplayValue("Novák"), {
			target: { value: "Petra" }
		});
		expect(screen.queryByText("Must differ from first name")).toBeNull();

		fireEvent.change(screen.getByDisplayValue("Jana"), {
			target: { value: "Petra" }
		});
		expect(
			(await screen.findAllByText("Must differ from first name")).length
		).toBeGreaterThan(0);
		fireEvent.click(screen.getByText("Save"));
		expect(onSave).not.toHaveBeenCalled();
	});

	const LINK_PROVIDER = {
		name: "link",
		actionUrls: {
			UPDATE_PROFILE: "https://idp.example.com/account",
			UPDATE_PASSWORD: "https://idp.example.com/password"
		}
	} as const;

	it("runs the IDP profile update and password change of the built-in deep-link sections through the provider", async () => {
		const startIdpAction = vi.fn(() => Promise.resolve());
		renderProfile(
			{
				sections: [{ id: "info", editMode: "deep-link" }],
				provider: LINK_PROVIDER,
				customizeProvider: builtIn => ({ ...builtIn, startIdpAction })
			},
			AuthenticationType.SAML
		);

		fireEvent.click(await screen.findByText("Edit at identity provider"));
		expect(
			screen.getByRole("heading", { name: "Change password" })
		).toBeDefined();
		fireEvent.click(screen.getByRole("button", { name: /Change password/ }));

		expect(screen.queryByText("Edit")).toBeNull();
		expect(
			screen.getByText(
				"You will be taken to the identity provider and returned here afterwards."
			)
		).toBeDefined();
		expect(startIdpAction.mock.calls).toEqual([
			["UPDATE_PROFILE"],
			["UPDATE_PASSWORD"]
		]);
	});

	it("shows the password section only on OAUTH2 and SAML logins", async () => {
		renderProfile({
			sections: [{ id: "info", editMode: "deep-link" }],
			provider: LINK_PROVIDER
		});

		expect(await screen.findByText("Edit at identity provider")).toBeDefined();
		expect(screen.queryByText("Change password")).toBeNull();
	});

	it("disables a deep-link button whose action the provider does not support, with a hint on hover", async () => {
		// the widgets tooltip positions itself with it, jsdom has none
		vi.stubGlobal(
			"IntersectionObserver",
			class {
				observe = vi.fn();
				unobserve = vi.fn();
				disconnect = vi.fn();
				takeRecords = vi.fn(() => []);
			}
		);
		onTestFinished(() => vi.unstubAllGlobals());
		const { container } = renderProfile(
			{ sections: [{ id: "info", editMode: "deep-link" }] },
			AuthenticationType.SAML
		);

		const password = await screen.findByRole("button", {
			name: /Change password/
		});
		expect((password as HTMLButtonElement).disabled).toBe(true);
		const edit = screen.getByRole("button", {
			name: /Edit at identity provider/
		});
		expect((edit as HTMLButtonElement).disabled).toBe(true);

		const hints = container.querySelectorAll(
			'[data-uaa-profile="action-not-supported"]'
		);
		expect(hints).toHaveLength(2);
		fireEvent.mouseOver(hints[1]);
		expect(
			await screen.findByText("The action is not supported")
		).toBeDefined();
	});

	it("runs a project's own deep-link action with its label, and reports when it fails", async () => {
		const action = vi.fn(() => Promise.reject(new Error("down")));
		renderProfile({
			sections: [
				{
					id: "hr",
					label: "HR",
					description: "Kept by the HR system.",
					editMode: "deep-link",
					deepLink: { action, actionButtonLabel: "Open HR" }
				}
			]
		});

		expect(await screen.findByText("Kept by the HR system.")).toBeDefined();
		fireEvent.click(screen.getByText("Open HR"));

		expect(
			await screen.findByText("The identity provider could not be reached.")
		).toBeDefined();
		expect(action).toHaveBeenCalledWith(
			expect.objectContaining({ data: expect.anything() })
		);
	});

	describe("before the page is left", () => {
		// what the browser does on a reload or a redirect; true when a listener asks the user
		function leavePage(): boolean {
			const event = new Event("beforeunload", { cancelable: true });
			window.dispatchEvent(event);
			return event.defaultPrevented;
		}

		function renderEditing(beforeUnload?: ProfileConfig["beforeUnload"]) {
			return renderProfile({
				beforeUnload,
				sections: [
					{
						id: "info",
						editMode: "in-app",
						inApp: { onSave: () => Promise.resolve() }
					}
				],
				fields: [{ key: "firstName", editable: true }]
			});
		}

		it("lets the page go while nothing is unsaved, and has the browser ask while something is", async () => {
			renderEditing();

			fireEvent.click(await screen.findByText("Edit"));
			// opened, but left as it was
			expect(leavePage()).toBe(false);

			fireEvent.change(screen.getByDisplayValue("Jana"), {
				target: { value: "Petra" }
			});
			expect(leavePage()).toBe(true);

			fireEvent.click(screen.getByText("Cancel"));
			await waitFor(() => expect(screen.queryByText("Cancel")).toBeNull());
			expect(leavePage()).toBe(false);
		});

		it("asks what the project's beforeUnload answers, with the profile context", async () => {
			const beforeUnload = vi.fn(
				(ctx: ProfileContext) => ctx.unsavedSections.length === 0
			);
			renderEditing(beforeUnload);

			fireEvent.click(await screen.findByText("Edit"));
			expect(leavePage()).toBe(true);
			expect(beforeUnload).toHaveBeenLastCalledWith(
				expect.objectContaining({ unsavedSections: [] })
			);

			fireEvent.change(screen.getByDisplayValue("Jana"), {
				target: { value: "Petra" }
			});
			expect(leavePage()).toBe(false);
			expect(beforeUnload).toHaveBeenLastCalledWith(
				expect.objectContaining({ unsavedSections: ["info"] })
			);
		});

		it("gives customizeProvider the current profile context, whose idp is the provider it returns", async () => {
			let seen:
				| { unsaved: readonly string[]; ownProvider: boolean }
				| undefined;
			renderProfile({
				sections: [
					{
						id: "info",
						editMode: "in-app",
						inApp: { onSave: () => Promise.resolve() }
					},
					{
						id: "hr",
						label: "HR",
						editMode: "deep-link",
						deepLink: { action: "UPDATE_PROFILE", actionButtonLabel: "Open HR" }
					}
				],
				fields: [{ key: "firstName", editable: true }],
				customizeProvider: (builtIn, _setting, ctx) => {
					const own: IdpProvider = {
						...builtIn,
						supportsAction: () => true,
						startIdpAction: () => {
							seen = {
								unsaved: ctx.unsavedSections,
								ownProvider: ctx.idp === own
							};
							return Promise.resolve();
						}
					};
					return own;
				}
			});

			fireEvent.click(await screen.findByText("Edit"));
			fireEvent.change(screen.getByDisplayValue("Jana"), {
				target: { value: "Petra" }
			});
			fireEvent.click(screen.getByText("Open HR"));

			await waitFor(() =>
				expect(seen).toEqual({ unsaved: ["info"], ownProvider: true })
			);
		});

		it("stops asking when the profile is gone", async () => {
			const { unmount } = renderEditing();
			fireEvent.click(await screen.findByText("Edit"));
			fireEvent.change(screen.getByDisplayValue("Jana"), {
				target: { value: "Petra" }
			});
			expect(leavePage()).toBe(true);

			unmount();
			expect(leavePage()).toBe(false);
		});
	});

	it("labels the in-app buttons as configured and shows a field label through labelComponent", async () => {
		renderProfile({
			sections: [
				{
					id: "info",
					editMode: "in-app",
					inApp: {
						onSave: () => Promise.resolve(),
						startEditingButtonLabel: "Change",
						saveButtonLabel: "Apply",
						cancelButtonLabel: "Back"
					}
				}
			],
			fields: [
				{
					key: "email",
					editable: true,
					labelComponent: ({ label }) => <span>{label} (i)</span>
				}
			]
		});

		expect(await screen.findByText("Email (i)")).toBeDefined();
		fireEvent.click(screen.getByText("Change"));
		expect(screen.getByText("Apply")).toBeDefined();
		fireEvent.click(screen.getByText("Back"));
		expect(screen.getByText("Change")).toBeDefined();
	});

	it("shows the server user and the project's data of the userProfile response", async () => {
		renderProfile(
			{
				sections: [{ id: "work", label: "Work" }],
				fields: [
					{
						key: "department",
						section: "work",
						value: "additionalProperties.work.department"
					}
				]
			},
			AuthenticationType.LOCAL,
			{
				user: {
					username: "jnovak",
					displayName: "Jana N.",
					additionalProperties: { work: { department: "Claims" } }
				}
			}
		);

		expect(await screen.findByText("Claims")).toBeDefined();
		expect(screen.getAllByText("Jana N.").length).toBeGreaterThan(0);
		// the store user is not used: what the server leaves out stays empty, but the built-in fields still show
		expect(screen.queryByText("jana@example.com")).toBeNull();
		for (const label of ["First name", "Last name", "Email"]) {
			expect(screen.getByText(label)).toBeDefined();
		}
		expect(screen.getAllByText("–").length).toBeGreaterThanOrEqual(3);
	});

	it("switches tabs from the tab navigation and reports the change", async () => {
		const onTabChange = vi.fn();
		renderProfile({
			onTabChange,
			tabs: [{ id: "work", label: "Work" }],
			sections: [{ id: "employment", tab: "work", label: "Employment" }],
			fields: [{ key: "username", section: "employment", label: "Login" }]
		});

		expect(await screen.findByText("General information")).toBeDefined();
		expect(screen.queryByText("Employment")).toBeNull();

		fireEvent.click(screen.getByText("Work"));

		expect(await screen.findByText("Employment")).toBeDefined();
		expect(screen.queryByText("General information")).toBeNull();
		expect(onTabChange).toHaveBeenCalledWith("work");
	});

	it("follows a controlled activeTab and only reports clicks", async () => {
		const onTabChange = vi.fn();
		const config: ProfileConfig = {
			activeTab: "work",
			onTabChange,
			tabs: [{ id: "work", label: "Work" }],
			sections: [{ id: "employment", tab: "work", label: "Employment" }],
			fields: [{ key: "username", section: "employment", label: "Login" }]
		};
		renderProfile(config);

		expect(await screen.findByText("Employment")).toBeDefined();
		expect(screen.queryByText("General information")).toBeNull();

		// the owner did not change activeTab, so the tab stays
		fireEvent.click(screen.getByText("Profile"));
		expect(onTabChange).toHaveBeenCalledWith("profile");
		expect(screen.getByText("Employment")).toBeDefined();
	});

	it("shows the icons of tabs and sections, by name or as an element", async () => {
		const { container } = renderProfile({
			tabs: [
				{ id: "profile", icon: "person" },
				{ id: "work", label: "Work", icon: <svg data-testid="work-icon" /> }
			],
			sections: [
				{ id: "info", icon: "badge" },
				{ id: "contact", label: "Contact" },
				{
					id: "employment",
					tab: "work",
					label: "Employment",
					icon: <svg data-testid="employment-icon" />
				}
			],
			fields: [
				{ key: "email", section: "contact" },
				{ key: "username", section: "employment", label: "Login" }
			]
		});

		await screen.findByText("General information");
		// the tab icons belong to the tab navigation, not to the tab content
		const tabIcon = screen.getByText("person");
		expect(tabIcon.closest('[data-uaa-profile="tab"]')).toBeNull();
		expect(
			screen.getByTestId("work-icon").closest('[data-uaa-profile="tab"]')
		).toBeNull();
		const info = container.querySelector('[data-section-id="info"]');
		expect(
			info?.querySelector('[data-uaa-profile="section-icon"]')?.textContent
		).toBe("badge");
		expect(
			info?.querySelector('[data-uaa-profile="section-header"] h3')?.textContent
		).toBe("General information");
		// without an icon, the header keeps its heading only
		const contact = container.querySelector(
			'[data-section-id="contact"] [data-uaa-profile="section-header"]'
		);
		expect(
			contact?.querySelector('[data-uaa-profile="section-icon"]')
		).toBeNull();
		expect(contact?.firstElementChild?.tagName).toBe("H3");

		fireEvent.click(screen.getByText("Work"));
		const employment = await screen.findByTestId("employment-icon");
		expect(
			employment.closest('[data-uaa-profile="section-icon"]')
		).not.toBeNull();
	});

	const TOKENS_TAB = {
		id: "tokens",
		label: "Tokens",
		component: () => <p>PAT list</p>
	};

	it("keeps the tabs when the first load fails, with the error and a retry in the tabs that show the data", async () => {
		const load = vi
			.fn()
			.mockRejectedValueOnce(new Error("down"))
			.mockResolvedValue({ username: "jnovak", email: "jana@example.com" });
		renderProfile({ dataSource: { load }, tabs: [TOKENS_TAB] });

		expect(
			await screen.findByText("The profile could not be loaded.")
		).toBeDefined();
		expect(screen.getByText("Profile")).toBeDefined();
		expect(screen.getByText("Tokens")).toBeDefined();

		fireEvent.click(screen.getByText("Try again"));
		expect(await screen.findByText("jana@example.com")).toBeDefined();
		expect(screen.queryByText("The profile could not be loaded.")).toBeNull();
	});

	it("still shows a tab with its own component when the first load fails", async () => {
		renderProfile({
			dataSource: { load: () => Promise.reject(new Error("down")) },
			tabs: [TOKENS_TAB],
			activeTab: "tokens"
		});

		expect(await screen.findByText("PAT list")).toBeDefined();
		expect(screen.queryByText("The profile could not be loaded.")).toBeNull();
	});

	it("edits sections independently of each other", async () => {
		const saveInfo = vi.fn(() => Promise.resolve());
		const saveWork = vi.fn(() => Promise.resolve());
		renderProfile(
			{
				sections: [
					{ id: "info", editMode: "in-app", inApp: { onSave: saveInfo } },
					{ id: "work", label: "Work", inApp: { onSave: saveWork } }
				],
				fields: [
					{ key: "firstName", editable: true },
					{
						key: "department",
						section: "work",
						value: "additionalProperties.work.department",
						editable: true
					}
				]
			},
			AuthenticationType.LOCAL,
			{
				user: {
					...USER,
					additionalProperties: { work: { department: "Claims" } }
				}
			}
		);

		const [editInfo, editWork] = await screen.findAllByText("Edit");
		fireEvent.click(editInfo);
		fireEvent.click(editWork);
		fireEvent.change(screen.getByDisplayValue("Jana"), {
			target: { value: "Johanna" }
		});
		fireEvent.change(screen.getByDisplayValue("Claims"), {
			target: { value: "IT" }
		});

		fireEvent.click(screen.getAllByText("Save")[1]);
		await waitFor(() => expect(screen.getAllByText("Save").length).toBe(1));
		expect(saveWork).toHaveBeenCalledTimes(1);
		expect(saveInfo).not.toHaveBeenCalled();
		// info is still in edit, with its draft
		expect(screen.getByDisplayValue("Johanna")).toBeDefined();
	});

	it("renders project tabs, sections and components from the config", async () => {
		const Billing = () => <p>Invoices</p>;
		const TwoFactor = ({ editMode }: { readonly editMode: string }) => (
			<p>Authenticator app, {editMode}</p>
		);
		renderProfile({
			tabs: [
				{
					id: "billing",
					label: "Billing",
					component: Billing,
					visible: ctx => ctx.hasRole("customer")
				}
			],
			sections: [
				{ id: "twoFactor", title: "Two-factor", component: TwoFactor }
			],
			fields: [
				{
					key: "email",
					readModeComponent: ({ value }) => (
						<a href={`mailto:${String(value)}`}>mail me</a>
					)
				}
			]
		});

		expect(await screen.findByText("Billing")).toBeDefined();
		expect(screen.getByText("Authenticator app, read-only")).toBeDefined();
		expect(screen.getByText("mail me").getAttribute("href")).toBe(
			"mailto:jana@example.com"
		);
	});

	it("marks its parts with data-uaa-profile attributes for the project's CSS", async () => {
		const { container } = renderProfile({
			sections: [
				{
					id: "info",
					editMode: "in-app",
					inApp: { onSave: () => Promise.resolve() }
				}
			],
			fields: [{ key: "email", editable: true, input: "email" }]
		});

		await screen.findByText("jana@example.com");
		const part = (selector: string) => container.querySelector(selector);
		expect(
			part(
				'[data-uaa-profile="root"] [data-uaa-profile="tab"][data-tab-id="profile"]'
			)
		).not.toBeNull();
		const info = part('[data-uaa-profile="section"][data-section-id="info"]');
		expect(info?.getAttribute("data-edit-mode")).toBe("in-app");
		expect(info?.hasAttribute("data-editing")).toBe(false);
		expect(
			info?.querySelector('[data-uaa-profile="section-header"] h3')
		).not.toBeNull();
		expect(info?.querySelector('[data-uaa-profile="identity"]')).not.toBeNull();
		const email = info?.querySelector(
			'[data-uaa-profile="fields"] > [data-uaa-profile="field"][data-field-key="email"]'
		);
		expect(email?.getAttribute("data-input")).toBe("email");
		expect(email?.hasAttribute("data-editable")).toBe(true);
		expect(
			email?.querySelector('[data-uaa-profile="field-label"]')?.textContent
		).toBe("Email");
		expect(
			email?.querySelector('[data-uaa-profile="field-value"]')?.textContent
		).toBe("jana@example.com");
		const username = part('[data-field-key="username"]');
		expect(username?.getAttribute("data-input")).toBe("text");
		expect(username?.hasAttribute("data-editable")).toBe(false);

		fireEvent.click(screen.getByText("Edit"));
		expect(info?.hasAttribute("data-editing")).toBe(true);
		expect(
			info?.querySelector('[data-uaa-profile="actions"]')?.textContent
		).toContain("Save");
	});

	describe("choice inputs", () => {
		const CONTACT = [
			{ value: "email", label: "E-mail" },
			{ value: "phone", label: "Phone" }
		];
		const CHANNELS = [
			{ value: "email", label: "E-mail" },
			{ value: "sms", label: "SMS" },
			{ value: "push", label: "Push" }
		];
		const YES_NO = [
			{ value: true, label: "uaaProfile.option.yes" },
			{ value: false, label: "uaaProfile.option.no" }
		];

		function renderChoices(
			settings: Readonly<Record<string, unknown>>,
			onSave = vi.fn((_changes: Readonly<Record<string, unknown>>) =>
				Promise.resolve()
			)
		) {
			renderProfile(
				{
					sections: [{ id: "prefs", label: "Preferences", inApp: { onSave } }],
					fields: [
						{
							key: "newsletter",
							section: "prefs",
							value: "additionalProperties.newsletter",
							input: "checkbox",
							editable: true
						},
						{
							key: "contact",
							section: "prefs",
							value: "additionalProperties.contact",
							input: "radio",
							options: CONTACT,
							editable: true
						},
						{
							key: "consent",
							section: "prefs",
							value: "additionalProperties.consent",
							input: "radio",
							options: YES_NO,
							editable: true
						},
						{
							key: "channels",
							section: "prefs",
							value: "additionalProperties.channels",
							input: "checkbox-group",
							options: CHANNELS,
							editable: true
						}
					]
				},
				AuthenticationType.LOCAL,
				{ user: { ...USER, additionalProperties: settings } }
			);
			return onSave;
		}

		const valueOf = (key: string) =>
			document.querySelector(
				`[data-field-key="${key}"] [data-uaa-profile="field-value"]`
			)?.textContent;

		it("shows yes or no, and the labels of the picked options in read mode", async () => {
			renderChoices({
				newsletter: true,
				contact: "phone",
				consent: false,
				channels: ["sms", "email"]
			});

			await screen.findByText("Preferences");
			expect(valueOf("newsletter")).toBe("Yes");
			expect(valueOf("contact")).toBe("Phone");
			expect(valueOf("consent")).toBe("No");
			expect(valueOf("channels")).toBe("SMS, E-mail");
		});

		it("shows a dash without a value, and No for an unticked checkbox", async () => {
			renderChoices({ newsletter: false, channels: [] });

			await screen.findByText("Preferences");
			expect(valueOf("newsletter")).toBe("No");
			expect(valueOf("contact")).toBe("–");
			expect(valueOf("channels")).toBe("–");
		});

		it("saves a boolean, the typed option value and the picked options in their order", async () => {
			const onSave = renderChoices({
				contact: "email",
				consent: false,
				channels: ["push"]
			});

			fireEvent.click(await screen.findByText("Edit"));
			fireEvent.click(screen.getByRole("checkbox", { name: "newsletter" }));
			fireEvent.click(screen.getByRole("radio", { name: "Phone" }));
			fireEvent.click(screen.getByRole("radio", { name: "Yes" }));
			fireEvent.click(screen.getByRole("checkbox", { name: "E-mail" }));
			fireEvent.click(screen.getByText("Save"));

			await waitFor(() => expect(onSave).toHaveBeenCalledTimes(1));
			expect(onSave.mock.calls[0][0]).toEqual({
				newsletter: true,
				contact: "phone",
				consent: true,
				channels: ["email", "push"]
			});
		});

		it("does not count a choice as changed when it shows the same as loaded", async () => {
			const onSave = renderChoices({ channels: ["sms"] });

			fireEvent.click(await screen.findByText("Edit"));
			// no value and unticked are the same; the same options in a new array are the same
			const newsletter = screen.getByRole("checkbox", { name: "newsletter" });
			fireEvent.click(newsletter);
			fireEvent.click(newsletter);
			const sms = screen.getByRole("checkbox", { name: "SMS" });
			fireEvent.click(sms);
			fireEvent.click(sms);
			fireEvent.click(screen.getByText("Save"));

			await waitFor(() => expect(screen.queryByText("Save")).toBeNull());
			expect(onSave).not.toHaveBeenCalled();
		});

		it("shows the values themselves in read mode when the options are loaded", async () => {
			const load = vi.fn(() => Promise.resolve(CHANNELS));
			renderProfile(
				{
					sections: [
						{
							id: "info",
							editMode: "in-app",
							inApp: { onSave: () => Promise.resolve() }
						}
					],
					fields: [
						{
							key: "channels",
							value: "additionalProperties.channels",
							input: "checkbox-group",
							options: load,
							editable: true
						}
					]
				},
				AuthenticationType.LOCAL,
				{
					user: { ...USER, additionalProperties: { channels: ["sms", "push"] } }
				}
			);

			await screen.findByText("sms, push");
			expect(load).not.toHaveBeenCalled();
			fireEvent.click(screen.getByText("Edit"));
			expect(
				await screen.findByRole("checkbox", { name: "SMS" })
			).toHaveProperty("checked", true);
			expect(screen.getByRole("checkbox", { name: "E-mail" })).toHaveProperty(
				"checked",
				false
			);
		});
	});

	describe("after an IDP action", () => {
		const origin = window.location.origin;

		// what the app's login callback does when Keycloak comes back with the given query
		function returnFromKeycloak(
			query: string,
			idpAction?: string
		): string | undefined {
			return idpActionReturnUrl(
				{ returnUrl: `${origin}/setting?tab=profile`, idpAction },
				`${origin}/callback?code=1&state=2&${query}`
			);
		}

		afterEach(() => {
			sessionStorage.clear();
			vi.useRealTimers();
		});

		it("shows the result in the active tab until it is dismissed, without touching the address", async () => {
			const returnUrl = returnFromKeycloak(
				"kc_action=UPDATE_PASSWORD&kc_action_status=success"
			);
			expect(returnUrl).toBe("/setting?tab=profile");
			window.history.replaceState({ key: "router" }, "", returnUrl);
			renderProfile({});

			const message = await screen.findByText(
				"Your password has been changed."
			);
			// the surface of the active tab: section, section list, surface
			const surface = screen.getByLabelText("General information").parentElement
				?.parentElement;
			expect(surface?.contains(message)).toBe(true);
			expect(window.location.pathname + window.location.search).toBe(
				"/setting?tab=profile"
			);
			expect(window.history.state).toEqual({ key: "router" });

			fireEvent.click(screen.getByText("Dismiss"));
			expect(screen.queryByText("Your password has been changed.")).toBeNull();
			window.history.replaceState(null, "", "/");
		});

		it("names the profile update when it succeeded, by the action of the state", async () => {
			returnFromKeycloak("kc_action_status=success", "UPDATE_PROFILE");
			renderProfile({});

			expect(
				await screen.findByText("Your profile has been updated.")
			).toBeDefined();
		});

		it("dismisses the result by itself after a few seconds", async () => {
			vi.useFakeTimers({ shouldAdvanceTime: true });
			returnFromKeycloak("kc_action_status=error");
			renderProfile({});

			await screen.findByText("The change at the identity provider failed.");
			act(() => vi.advanceTimersByTime(8000));
			expect(
				screen.queryByText("The change at the identity provider failed.")
			).toBeNull();
		});

		it("hands the result to onIdpActionResult instead of showing it, only once", async () => {
			returnFromKeycloak("kc_action_status=cancelled");
			const onIdpActionResult = vi.fn();
			renderProfile({ onIdpActionResult });

			await screen.findByText("General information");
			expect(onIdpActionResult).toHaveBeenCalledTimes(1);
			expect(onIdpActionResult).toHaveBeenCalledWith({
				action: undefined,
				status: "cancelled"
			});
			expect(
				screen.queryByText("The change at the identity provider was cancelled.")
			).toBeNull();

			cleanup();
			const later = vi.fn();
			renderProfile({ onIdpActionResult: later });
			await screen.findByText("General information");
			expect(later).not.toHaveBeenCalled();
		});

		it("shows nothing for a status it does not know, or a result that waited too long", async () => {
			vi.useFakeTimers({ shouldAdvanceTime: true });
			returnFromKeycloak("kc_action_status=pending");
			const onIdpActionResult = vi.fn();
			renderProfile({ onIdpActionResult });
			await screen.findByText("General information");

			cleanup();
			returnFromKeycloak("kc_action_status=success");
			vi.advanceTimersByTime(5 * 60 * 1000 + 1);
			renderProfile({ onIdpActionResult });
			await screen.findByText("General information");

			expect(onIdpActionResult).not.toHaveBeenCalled();
		});
	});
});
