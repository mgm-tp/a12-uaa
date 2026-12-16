// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { UAAServiceWorker } from "@com.mgmtp.a12.uaa/uaa-authentication-client";
import { DEVAPPS_CONFIGURATION } from "./uaaConfiguration.js";

UAAServiceWorker.register([`${DEVAPPS_CONFIGURATION.serverUrl}/image`]);
