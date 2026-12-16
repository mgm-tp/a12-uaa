// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { actionCreatorFactory } from "typescript-fsa";
import { AnyAction } from "redux";
import type { Locale } from "@com.mgmtp.a12.utils/utils-localization";
import { Selector } from "@com.mgmtp.a12.client/client-core";

export namespace Localization {
  const factory = actionCreatorFactory("Locale");
  export const setLocale = factory<string>("SET");

  const initialState = {
    locale: sessionStorage.getItem("locale") || "en_US",
  };

  export function localeReducer(state = initialState, action: AnyAction) {
    if (setLocale.match(action)) {
      return { ...state, locale: action.payload };
    }

    return state;
  }

  export function selectLocale(): Selector<Locale> {
    return (state: object) =>
      (state as { appReducer: { locale: Locale } }).appReducer.locale;
  }
}
