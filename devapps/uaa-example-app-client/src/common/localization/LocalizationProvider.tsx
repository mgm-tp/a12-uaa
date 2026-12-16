// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { Container } from "@com.mgmtp.a12.widgets/widgets-core";
import {
  defaultDataFormats,
  defaultLocalizerFactory,
  defaultValueConversion,
  Locale,
} from "@com.mgmtp.a12.utils/utils-localization";
import { useSelector } from "react-redux";
import { LocalizerContext } from "@com.mgmtp.a12.utils/utils-localization-react";
import {
  A11YLanguageContext,
  getA11yResource,
} from "@com.mgmtp.a12.widgets/widgets-core";
import { localeJsonResource } from "../localization/resources.js";
import { Localization } from "../localization/localization.js";

export const LocalizationProvider: React.FC<Container> = ({ children }) => {
  const localeString = useSelector(Localization.selectLocale()) as unknown as string;
  const locale = Locale.fromString(localeString) as Locale;

  const localizer = defaultLocalizerFactory({
    locale,
    fallbackLocales: [Locale.fromString("en_US")],
    translationSource: localeJsonResource,
  });
  const dataFormats = defaultDataFormats(locale);
  const conversion = defaultValueConversion(dataFormats);

  return (
    <LocalizerContext.Provider
      value={{ locale, dataFormats, localizer, conversion }}
    >
      <A11YLanguageContext.Provider
        value={getA11yResource(locale.language || "en")}
      >
        {children}
      </A11YLanguageContext.Provider>
    </LocalizerContext.Provider>
  );
};
