// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
  A12ApplicationConfig,
  ComposeEnhancer,
} from "@com.mgmtp.a12.client/client-core";
import { compose } from "redux";

type ReduxDevToolsCompose = typeof compose;

declare let window: Window & {
  __REDUX_DEVTOOLS_EXTENSION_COMPOSE__?: ReduxDevToolsCompose;
};

export function getComposeWithDevTools(): ReduxDevToolsCompose {
  return typeof window !== "undefined" &&
    window.__REDUX_DEVTOOLS_EXTENSION_COMPOSE__ !== undefined
    ? window.__REDUX_DEVTOOLS_EXTENSION_COMPOSE__
    : compose;
}

export function createComposeEnhancer(): ComposeEnhancer {
  return ((...enhancers: unknown[]) =>
    getComposeWithDevTools()(
      ...(enhancers as Parameters<typeof compose>),
    )) as ComposeEnhancer;
}

export const withReduxDevtool = <T extends A12ApplicationConfig>(
  cfg: T,
): T => ({
  ...cfg,
  config: { ...cfg.config, composeEnhancer: createComposeEnhancer() },
});
