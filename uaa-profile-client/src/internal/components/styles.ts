// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { styled } from "styled-components";

import { flatTheme } from "@com.mgmtp.a12.widgets/widgets-core";

type WidgetsTheme = typeof flatTheme;

/**
 * A custom property a project may set on any element around the profile, with the built-in look as fallback. The
 * names are public: they are documented, and renaming one is a breaking change.
 */
const prop = (name: string, fallback: string): string =>
	`var(--uaa-profile-${name}, ${fallback})`;

const PADDING_INLINE = prop("padding-inline", "24px");
const SECTION_PADDING_BLOCK = prop("section-padding-block", "16px");
const SECTION_GAP = prop("section-gap", "12px");
const DIVIDER = prop("divider", flatTheme.colors.divider.color);
const LABEL_WIDTH = prop("label-width", "200px");
const LABEL_FONT_SIZE = prop("label-font-size", "0.75rem");
const ROW_GAP = prop("row-gap", "10px");
const COLUMN_GAP = prop("column-gap", "16px");
const EDITOR_MAX_WIDTH = prop("editor-max-width", "700px");
const OPTIONS_DIRECTION = prop("options-direction", "column");
const OPTIONS_GAP = prop("options-gap", "16px");

// the theme the app provides, so a project theme wins; the flat theme when there is none
const surface = ({ theme }: { theme: unknown }): string =>
	(theme as Partial<WidgetsTheme> | undefined)?.colors?.background
		?.primaryBackground ?? flatTheme.colors.background.primaryBackground;

export const Frame = styled.div`
	display: flex;
	flex-direction: column;
	min-width: 0;
`;

/** Ground of the active tab: the theme's primary background, no padding, height or scrolling of its own. */
export const TabSurface = styled.div`
	display: flex;
	flex-direction: column;
	min-width: 0;
	background: ${surface};
`;

/** A message on top of the active tab, e.g. the result of an IDP action; aligned with the sections. */
export const TabNotice = styled.div`
	padding: 16px ${PADDING_INLINE} 0;
`;

/** The sections UAA renders itself, e.g. of `profile`; a tab with its own `component` sets its padding. */
export const SectionList = styled.div`
	padding: 0 ${PADDING_INLINE};
`;

export const SectionBox = styled.section`
	display: flex;
	flex-direction: column;
	gap: ${SECTION_GAP};
	padding: ${SECTION_PADDING_BLOCK} 0;
	min-width: 0;

	& + & {
		border-top: 1px solid ${DIVIDER};
	}
`;

export const SectionHeader = styled.div`
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	justify-content: space-between;
	gap: 8px 16px;

	h3 {
		margin: 0;
	}
`;

/** The icon and heading of a section that has an icon. */
export const SectionTitle = styled.div`
	display: flex;
	align-items: center;
	gap: ${prop("section-icon-gap", "8px")};

	[data-uaa-profile="section-icon"] {
		display: inline-flex;
	}
	
	h3 {
        padding: 0;
	}
`;

export const Actions = styled.div`
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	gap: 8px;
`;

/** Holds an input of the edit mode, so it does not stretch over a wide section. */
export const EditorBox = styled.div`
	max-width: ${EDITOR_MAX_WIDTH};
`;

/** The fields of a section, one below the other; a project's CSS may turn it into a grid of field cells. */
export const Fields = styled.dl`
	display: flex;
	flex-direction: column;
	gap: ${ROW_GAP};
	margin: 0;
	min-width: 0;
`;

/** One field: its label beside its value, or above it on a narrow screen. */
export const FieldCell = styled.div`
	display: grid;
	grid-template-columns:
		minmax(min(120px, ${LABEL_WIDTH}), ${LABEL_WIDTH})
		minmax(0, 1fr);
	column-gap: ${COLUMN_GAP};
	align-items: center;
	min-width: 0;

	/* a group of choices is taller than its label */
	&[data-input="radio"],
	&[data-input="checkbox-group"] {
		align-items: start;
	}

	dt {
		font-size: ${LABEL_FONT_SIZE};
	}

	dd {
		margin: 0;
		min-width: 0;
		overflow-wrap: anywhere;
		font-size: 1rem;
	}

	/*
	 * The choices of radio and checkbox-group, one below the other or side by side. Only this rule depends on how the
	 * widgets render a group: the item container is the radiogroup, or the last child of the checkbox group.
	 */
	[data-role="radio-group"] > [role="radiogroup"],
	[data-role="checkbox-group"] > :last-child {
		display: flex;
		flex-direction: ${OPTIONS_DIRECTION};
		flex-wrap: wrap;
		column-gap: ${OPTIONS_GAP};

		> * {
			width: auto;
		}
	}

	@media (max-width: 560px) {
		grid-template-columns: minmax(0, 1fr);
		row-gap: 2px;
	}
`;

export const Identity = styled.div`
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	gap: 14px;
`;

export const Who = styled.div`
	display: flex;
	flex-direction: column;
	min-width: 0;

	strong {
		font-size: 1.1rem;
	}
`;

export const AvatarCircle = styled.div`
	width: 56px;
	height: 56px;
	border-radius: 50%;
	overflow: hidden;
	flex: none;
	display: grid;
	place-items: center;
	font-weight: 600;
	font-size: 1.2em;
	background: ${flatTheme.colors.interaction.selected.colorDark};
	color: #fff;

	img {
		width: 100%;
		height: 100%;
		object-fit: cover;
	}
`;

export const Muted = styled.p`
	margin: 0;
`;
