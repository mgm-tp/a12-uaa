// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { UaaPatManagement } from "@com.mgmtp.a12.uaa/uaa-authentication-pat-ui";
import { styled } from "styled-components";

import { PatUsageDemo } from "./PatUsageDemo.js";

// a tab with its own component sets its own padding
const PatTab = styled.div`
	padding: 16px 0 0 0;
`;

export const PatScreen = () => (
	<PatTab>
		<UaaPatManagement
			title={null}
			allowNonExpiring={false}
			defaultLifetimeDays={30}
		/>
		<PatUsageDemo />
	</PatTab>
);
