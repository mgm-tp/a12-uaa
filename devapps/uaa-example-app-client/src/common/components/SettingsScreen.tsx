// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { useMemo } from "react";
import { useSearchParams } from "react-router-dom";

import { UaaProfile } from "@com.mgmtp.a12.uaa/uaa-profile-client";

import { profileConfig } from "./profileConfig.js";

// the active tab lives in the URL (?tab=pat), so it survives the round trip to the IDP
export const SettingsScreen = () => {
  const [searchParams, setSearchParams] = useSearchParams();
  const activeTab = searchParams.get("tab") ?? undefined;
  const config = useMemo(
    () => ({
      ...profileConfig,
      activeTab,
      onTabChange: (tab: string) => setSearchParams({ tab }, { replace: true }),
    }),
    [activeTab, setSearchParams],
  );
  return <UaaProfile config={config} />;
};
