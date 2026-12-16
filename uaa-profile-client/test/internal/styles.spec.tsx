// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import * as React from "react";
import { describe, expect, it } from "vitest";
import { render, screen } from "@testing-library/react";
import { ThemeProvider } from "styled-components";

import {
	CheckboxGroup,
	flatTheme,
	Radio
} from "@com.mgmtp.a12.widgets/widgets-core";

import { FieldCell, TabSurface } from "../../src/internal/components/styles.js";

const backgroundOf = (testId: string) =>
	getComputedStyle(screen.getByTestId(testId)).backgroundColor;

describe("TabSurface", () => {
	it("takes the primary background of the app's theme", () => {
		const theme = {
			...flatTheme,
			colors: {
				...flatTheme.colors,
				background: {
					...flatTheme.colors.background,
					primaryBackground: "#123456"
				}
			}
		};
		render(
			<ThemeProvider theme={theme}>
				<TabSurface data-testid="surface" />
			</ThemeProvider>
		);
		expect(backgroundOf("surface")).toBe("rgb(18, 52, 86)");
	});

	it("falls back to the flat theme without a theme", () => {
		render(<TabSurface data-testid="plain" />);
		expect(backgroundOf("plain")).toBe("rgb(255, 255, 255)");
	});
});

describe("FieldCell", () => {
	// the options-direction rule reaches into the widgets' markup; this fails when a widgets update changes it
	it("finds the container of the choices of radio and checkbox-group", () => {
		const { container } = render(
			<ThemeProvider theme={flatTheme}>
				<FieldCell>
					<Radio
						label="Contact"
						hideLabel
						name="contact"
						error
						errorMessage="Pick one"
					>
						<Radio.Item label="E-mail" value="email" />
						<Radio.Item label="Phone" value="phone" />
					</Radio>
					<CheckboxGroup
						label="Channels"
						hideLabel
						error
						errorMessage="Pick one"
					>
						<CheckboxGroup.Item label="SMS" value="sms" />
						<CheckboxGroup.Item label="Push" value="push" />
					</CheckboxGroup>
				</FieldCell>
			</ThemeProvider>
		);
		const radios = container.querySelector(
			'[data-role="radio-group"] > [role="radiogroup"]'
		);
		const checkboxes = container.querySelector(
			'[data-role="checkbox-group"] > :last-child'
		);
		expect(
			radios?.querySelectorAll(":scope > * input[type=radio]").length
		).toBe(2);
		expect(
			checkboxes?.querySelectorAll(":scope > * input[type=checkbox]").length
		).toBe(2);
	});
});
