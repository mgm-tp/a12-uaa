// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import * as React from "react";
import { LocalizerContext } from "@com.mgmtp.a12.utils/utils-localization-react";
import { currentVersion } from "../version.js";

export const HeaderLabel: React.FC = () => {
	const { localizer } = React.useContext(LocalizerContext);

	const localize = (key: string) => localizer({ key });

	return (
		<span>
      {localize("headerLabel")} - {localize("versionLabel")} {currentVersion}
    </span>
	);
};