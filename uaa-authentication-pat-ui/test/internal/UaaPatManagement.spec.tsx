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
import * as React from "react";
import { beforeEach, describe, expect, it, vi } from "vitest";
import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { ThemeProvider } from "styled-components";

import { ConnectorLocator } from "@com.mgmtp.a12.utils/utils-connector";
import { flatTheme } from "@com.mgmtp.a12.widgets/widgets-core";

import { UaaPatManagement, UaaPatManagementProps } from "../../src/index.js";

/**
 * The widgets need a theme, exactly as in a hosting application. Nothing else is provided — in particular no Redux
 * store and no provider of the UI package itself.
 */
const renderScreen = (props: UaaPatManagementProps = {}) =>
	render(
		<ThemeProvider theme={flatTheme}>
			<UaaPatManagement {...props} />
		</ThemeProvider>
	);

interface RecordedRequest {
	readonly method: string;
	readonly relativeUrl: string;
	readonly body?: unknown;
}

const ACTIVE_TOKEN = {
	tokenId: "tid-1",
	name: "CI pipeline",
	createdAt: "2026-01-01T10:00:00Z",
	expiresAt: "2026-04-01T10:00:00Z",
	revoked: false,
	revokedAt: null,
	lastUsedAt: null,
	active: true
};

const CREATED = {
	tokenId: "tid-2",
	token: "uaapat_tid-2_thesecretpart",
	name: "Laptop",
	createdAt: "2026-01-02T10:00:00Z",
	expiresAt: "2026-02-01T10:00:00Z"
};

let requests: RecordedRequest[] = [];
let listResponse: unknown[] = [];

/**
 * Installs a fake server connector, exactly as `UaaClient` would during startup — that is the only collaborator this
 * component has.
 */
function installConnector(): void {
	const fetchData = (request: RecordedRequest): Promise<Response> => {
		requests.push(request);
		if (request.method === "GET") {
			return Promise.resolve(
				new Response(JSON.stringify(listResponse), { status: 200 })
			);
		}
		if (request.method === "POST") {
			listResponse = [...listResponse, ACTIVE_TOKEN];
			return Promise.resolve(
				new Response(JSON.stringify(CREATED), { status: 201 })
			);
		}
		return Promise.resolve(new Response(null, { status: 204 }));
	};
	ConnectorLocator.createInstance({
		getBaseUrl: () => "http://localhost:8080",
		fetchData
	} as never);
}

describe("UaaPatManagement", () => {
	beforeEach(() => {
		requests = [];
		listResponse = [];
		installConnector();
	});

	it("renders without any Redux store and loads the token list", async () => {
		// no Provider, no store: mounting the component must be the whole integration
		listResponse = [ACTIVE_TOKEN];
		renderScreen();

		await waitFor(() => expect(screen.getByText("CI pipeline")).toBeDefined());
		expect(requests).toHaveLength(1);
		expect(requests[0]).toMatchObject({
			method: "GET",
			relativeUrl: "/pat"
		});
	});

	it("shows the created token once and drops it when the view is closed", async () => {
		renderScreen();
		await waitFor(() =>
			expect(
				screen.getByText("You have no personal access tokens yet.")
			).toBeDefined()
		);

		fireEvent.click(screen.getByText("Generate new token"));
		fireEvent.change(screen.getByLabelText("Token name"), {
			target: { value: "Laptop" }
		});
		fireEvent.change(screen.getByLabelText("Valid for (days)"), {
			target: { value: "30" }
		});
		fireEvent.click(screen.getByText("Generate token"));

		await waitFor(() =>
			expect(screen.getByDisplayValue(CREATED.token)).toBeDefined()
		);
		const createRequest = requests.find(request => request.method === "POST");
		expect(createRequest?.body).toBe(
			JSON.stringify({ name: "Laptop", expiresInDays: 30 })
		);

		fireEvent.click(screen.getByText("Done"));
		await waitFor(() =>
			expect(screen.queryByDisplayValue(CREATED.token)).toBeNull()
		);
	});

	it("revokes a token only after the confirmation, and reloads the list", async () => {
		listResponse = [ACTIVE_TOKEN];
		renderScreen();
		await waitFor(() => expect(screen.getByText("CI pipeline")).toBeDefined());

		// by role: the column header carries the same word as hidden text for screen readers
		fireEvent.click(screen.getByRole("button", { name: "Revoke" }));

		// the row button opens the confirmation and sends nothing
		expect(screen.getByText(/Revoking is permanent/)).toBeDefined();
		expect(requests.some(request => request.method === "DELETE")).toBe(false);

		// the confirmation's own button, not the one in the row
		fireEvent.click(screen.getAllByRole("button", { name: "Revoke" })[1]);

		const listRequestCount = () =>
			requests.filter(request => request.method === "GET").length;
		await waitFor(() => expect(listRequestCount()).toBe(2));
		expect(requests.find(request => request.method === "DELETE")).toMatchObject(
			{
				relativeUrl: "/pat/tid-1"
			}
		);
	});

	it("surfaces the server's message when a creation policy rejects the request", async () => {
		const rejection =
			"The requested lifetime of 900 days exceeds the maximum of 90 days.";
		ConnectorLocator.createInstance({
			getBaseUrl: () => "http://localhost:8080",
			fetchData: (request: RecordedRequest) =>
				request.method === "GET"
					? Promise.resolve(new Response("[]", { status: 200 }))
					: Promise.resolve(
							new Response(JSON.stringify({ message: rejection }), {
								status: 400
							})
						)
		} as never);
		const onError = vi.fn();
		renderScreen({ onError });
		await waitFor(() =>
			expect(
				screen.getByText("You have no personal access tokens yet.")
			).toBeDefined()
		);

		fireEvent.click(screen.getByText("Generate new token"));
		fireEvent.change(screen.getByLabelText("Token name"), {
			target: { value: "Too long" }
		});
		fireEvent.change(screen.getByLabelText("Valid for (days)"), {
			target: { value: "900" }
		});
		// the dialog's own submit button, not the one that opened it
		fireEvent.click(screen.getByText("Generate token"));

		await waitFor(() => expect(screen.getByText(rejection)).toBeDefined());
		expect(onError).toHaveBeenCalledWith(rejection);
	});

	it("rejects a lifetime that is not a positive whole number of days before sending", async () => {
		renderScreen();
		await waitFor(() =>
			expect(
				screen.getByText("You have no personal access tokens yet.")
			).toBeDefined()
		);

		fireEvent.click(screen.getByText("Generate new token"));
		fireEvent.change(screen.getByLabelText("Token name"), {
			target: { value: "Laptop" }
		});
		fireEvent.change(screen.getByLabelText("Valid for (days)"), {
			target: { value: "0" }
		});
		fireEvent.click(screen.getByText("Generate token"));

		await waitFor(() =>
			expect(
				screen.getByText("Enter a whole number of days greater than zero")
			).toBeDefined()
		);
		expect(requests.some(request => request.method === "POST")).toBe(false);
	});

	it("demands a lifetime while non-expiring tokens are not allowed", async () => {
		renderScreen();
		await waitFor(() =>
			expect(
				screen.getByText("You have no personal access tokens yet.")
			).toBeDefined()
		);

		fireEvent.click(screen.getByText("Generate new token"));
		fireEvent.change(screen.getByLabelText("Token name"), {
			target: { value: "Laptop" }
		});
		// the hint about a non-expiring token would be a lie here
		expect(
			screen.queryByText("Leave empty and the token will never expire.")
		).toBeNull();
		fireEvent.click(screen.getByText("Generate token"));

		await waitFor(() =>
			expect(screen.getByText("An expiry day is required")).toBeDefined()
		);
		expect(requests.some(request => request.method === "POST")).toBe(false);
	});

	it("accepts an empty lifetime and announces it once non-expiring tokens are allowed", async () => {
		renderScreen({ allowNonExpiring: true });
		await waitFor(() =>
			expect(
				screen.getByText("You have no personal access tokens yet.")
			).toBeDefined()
		);

		fireEvent.click(screen.getByText("Generate new token"));
		expect(
			screen.getByText("Leave empty and the token will never expire.")
		).toBeDefined();
		fireEvent.change(screen.getByLabelText("Token name"), {
			target: { value: "Laptop" }
		});
		fireEvent.click(screen.getByText("Generate token"));

		await waitFor(() =>
			expect(requests.some(request => request.method === "POST")).toBe(true)
		);
		// no expiresInDays at all — the server decides, which is what "never expires" means on the wire
		expect(requests.find(request => request.method === "POST")?.body).toBe(
			JSON.stringify({ name: "Laptop" })
		);
	});

	it("starts the dialog with the configured default lifetime", async () => {
		renderScreen({ defaultLifetimeDays: 90 });
		await waitFor(() =>
			expect(
				screen.getByText("You have no personal access tokens yet.")
			).toBeDefined()
		);

		fireEvent.click(screen.getByText("Generate new token"));

		expect(screen.getByLabelText("Valid for (days)")).toHaveProperty(
			"value",
			"90"
		);
	});

	it("abandons a revocation when the confirmation is cancelled", async () => {
		listResponse = [ACTIVE_TOKEN];
		renderScreen();
		await waitFor(() => expect(screen.getByText("CI pipeline")).toBeDefined());

		fireEvent.click(screen.getByRole("button", { name: "Revoke" }));
		fireEvent.click(screen.getByText("Cancel"));

		await waitFor(() =>
			expect(screen.queryByText(/Revoking is permanent/)).toBeNull()
		);
		expect(requests.some(request => request.method === "DELETE")).toBe(false);
	});

	it("does not carry a creation error out of the dialog or into the next one", async () => {
		const rejection = "The requested lifetime exceeds the maximum.";
		ConnectorLocator.createInstance({
			getBaseUrl: () => "http://localhost:8080",
			fetchData: (request: RecordedRequest) =>
				request.method === "GET"
					? Promise.resolve(new Response("[]", { status: 200 }))
					: Promise.resolve(
							new Response(JSON.stringify({ message: rejection }), {
								status: 400
							})
						)
		} as never);
		renderScreen();
		await waitFor(() =>
			expect(
				screen.getByText("You have no personal access tokens yet.")
			).toBeDefined()
		);

		fireEvent.click(screen.getByText("Generate new token"));
		fireEvent.change(screen.getByLabelText("Token name"), {
			target: { value: "Too long" }
		});
		fireEvent.change(screen.getByLabelText("Valid for (days)"), {
			target: { value: "900" }
		});
		fireEvent.click(screen.getByText("Generate token"));
		await waitFor(() => expect(screen.getByText(rejection)).toBeDefined());

		// cancelling takes the message with the form it belongs to — it must not appear next to the token list
		fireEvent.click(screen.getByText("Cancel"));
		await waitFor(() => expect(screen.queryByText(rejection)).toBeNull());

		// and it must not greet the user again in the next, empty dialog
		fireEvent.click(screen.getByText("Generate new token"));
		expect(screen.queryByText(rejection)).toBeNull();
	});

	it("reads the server message out of the connector's own error rejection", async () => {
		// the connector's DefaultErrorResponseFilter consumes a JSON error response and rejects with a plain object;
		// unwrapped naively that reached the user as "[object Object]"
		const rejection =
			"You already own the maximum of 5 personal access tokens.";
		ConnectorLocator.createInstance({
			getBaseUrl: () => "http://localhost:8080",
			fetchData: (request: RecordedRequest) =>
				request.method === "GET"
					? Promise.resolve(new Response("[]", { status: 200 }))
					: Promise.reject({
							status: 400,
							content: { message: rejection },
							url: "http://localhost:8080/pat"
						})
		} as never);
		const onError = vi.fn();
		renderScreen({ onError });
		await waitFor(() =>
			expect(
				screen.getByText("You have no personal access tokens yet.")
			).toBeDefined()
		);

		fireEvent.click(screen.getByText("Generate new token"));
		fireEvent.change(screen.getByLabelText("Token name"), {
			target: { value: "One too many" }
		});
		fireEvent.change(screen.getByLabelText("Valid for (days)"), {
			target: { value: "30" }
		});
		fireEvent.click(screen.getByText("Generate token"));

		await waitFor(() => expect(screen.getByText(rejection)).toBeDefined());
		expect(onError).toHaveBeenCalledWith(rejection);
	});

	it("still shows the created token when the list reload afterwards fails", async () => {
		let createDone = false;
		ConnectorLocator.createInstance({
			getBaseUrl: () => "http://localhost:8080",
			fetchData: (request: RecordedRequest) => {
				if (request.method === "POST") {
					createDone = true;
					return Promise.resolve(
						new Response(JSON.stringify(CREATED), { status: 201 })
					);
				}
				if (createDone) {
					return Promise.reject(new Error("list unavailable"));
				}
				return Promise.resolve(new Response("[]", { status: 200 }));
			}
		} as never);
		renderScreen();
		await waitFor(() =>
			expect(
				screen.getByText("You have no personal access tokens yet.")
			).toBeDefined()
		);

		fireEvent.click(screen.getByText("Generate new token"));
		fireEvent.change(screen.getByLabelText("Token name"), {
			target: { value: "Laptop" }
		});
		fireEvent.change(screen.getByLabelText("Valid for (days)"), {
			target: { value: "30" }
		});
		fireEvent.click(screen.getByText("Generate token"));

		await waitFor(() =>
			expect(screen.getByDisplayValue(CREATED.token)).toBeDefined()
		);
	});
});
