// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { Container } from "@com.mgmtp.a12.widgets/widgets-core";
import { shouldForwardProp } from "@com.mgmtp.a12.widgets/widgets-core";
import { GlobalStyles } from "@com.mgmtp.a12.widgets/widgets-core";
import { flatTheme } from "@com.mgmtp.a12.widgets/widgets-core";
import { StyleSheetManager, ThemeProvider } from "styled-components";

export const ThemeContextProvider: React.FC<Container> = ({ children }) => (
  <StyleSheetManager
    enableVendorPrefixes={true}
    shouldForwardProp={shouldForwardProp}
  >
    <ThemeProvider theme={flatTheme}>
      <GlobalStyles />
      {children}
    </ThemeProvider>
  </StyleSheetManager>
);
