// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import "../common/dev.config.js";
import "../common/ServiceWorker.js";
import "@com.mgmtp.a12.widgets/widgets-core/styles/basic.css";

import { createRoot } from "react-dom/client";
import { Provider } from "react-redux";
import { uaaClientConfigure } from "../common/uaaConfiguration.js";
import appModel from "./appmodel.json" with { type: "json" };
import { Localization } from "../common/localization/localization.js";
import {
  logoutFailedSaga,
  withEditableRowTable,
  withFrameLayout,
  withLocalizationProvider,
  withLoginPage,
  withThemeProvider,
} from "./composables.js";
import { withReduxDevtool } from "../common/redux.js";
import {
  A12ApplicationConfig,
  addCustomSagas,
  createA12ApplicationSetup,
  withModel,
  addReducerMap,
} from "@com.mgmtp.a12.client/client-core";
import { pipe } from "fp-ts/lib/function.js";
import { withPlatformModelLoader } from "@com.mgmtp.a12.client/client-core/modelLoader";
import { withUaa } from "@com.mgmtp.a12.uaa/uaa-authentication-a12-client";

const initialConfig: A12ApplicationConfig = {
  config: {},
  uaa: { configuration: uaaClientConfigure },
};

const { store, Component, initialActions } = createA12ApplicationSetup(
  pipe(
    initialConfig,
    withModel(appModel),
    addReducerMap({ appReducer: Localization.localeReducer }),
    addCustomSagas(logoutFailedSaga),
    withPlatformModelLoader,

    withUaa,
    withFrameLayout,
    withLoginPage,

    withThemeProvider,
    withLocalizationProvider,
    withReduxDevtool,
    withEditableRowTable,
  ),
);

initialActions().then(() => {
  const root = document.getElementById("root");

  if (root) {
    createRoot(root).render(<Provider store={store}>{Component}</Provider>);
  }
});
