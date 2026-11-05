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
import {
  flatTheme,
  TAB_PANEL_CLASS_NAME,
  TabPanel,
} from "@com.mgmtp.a12.widgets/widgets-core";
import { styled } from "styled-components";

import { PatScreen } from "./PatScreen.js";

const PAT_TAB = "pat";

const SETTINGS_COLORS = {
  rule: flatTheme.colors.divider.color,
  tab: flatTheme.colors.interaction.color,
  selectedTab: flatTheme.colors.interaction.selected.colorDark,
};

const QuietTabs = styled.div`
  .${TAB_PANEL_CLASS_NAME} {
    height: auto;
  }

  /* one rule under the whole bar, in place of the coloured band */
  .${TAB_PANEL_CLASS_NAME}__tabs.${TAB_PANEL_CLASS_NAME}__tabs {
    background: transparent;
    border-bottom: 1px solid ${SETTINGS_COLORS.rule};
  }

  .${TAB_PANEL_CLASS_NAME}__tab.${TAB_PANEL_CLASS_NAME}__tab {
    background: transparent;
    color: ${SETTINGS_COLORS.tab};
  }

  /* the selected tab carries a bar under its own label and nothing else */
  .${TAB_PANEL_CLASS_NAME}__tab.${TAB_PANEL_CLASS_NAME}__tab--selected {
    background: transparent;
    color: ${SETTINGS_COLORS.selectedTab};

    &::before {
      border-width: 0;
    }

    &::after {
      top: auto;
      bottom: 0;
      height: 3px;
      background-color: ${SETTINGS_COLORS.selectedTab};
    }
  }

  /*
   * The panel of a main navigation carries the theme's own ground - a settings page keeps the page's. Its
   * hidden overflow goes with it: it exists to contain the scrolling below, which no longer happens here.
   */
  .${TAB_PANEL_CLASS_NAME}__panel.${TAB_PANEL_CLASS_NAME}__panel {
    background: transparent;
    overflow: visible;
  }

  /*
   * No frame around the content, and room between it and the bar. The panel scrolls its content on its own, which
   * puts a scrollbar next to a screen far shorter than the viewport - the page is what scrolls here.
   */
  .${TAB_PANEL_CLASS_NAME}__content.${TAB_PANEL_CLASS_NAME}__content {
    border: none;
    padding-top: 16px;
    overflow-y: visible;
  }
`;

export const SettingsScreen = () => {
  const [selectedTab, setSelectedTab] = React.useState(PAT_TAB);

  return (
    <QuietTabs>
      <TabPanel
        orientation="horizontal"
        tabs={[{ value: PAT_TAB, children: "Personal access tokens" }]}
        value={selectedTab}
        onSelect={tab => setSelectedTab(tab.value)}
        tabListAriaLabel="Settings"
      >
        <PatScreen />
      </TabPanel>
    </QuietTabs>
  );
};
