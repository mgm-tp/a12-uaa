#!/usr/bin/env node
// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { createCodemodCLI } from "@com.mgmtp.a12.devtools/codemod";

import { topLevelImportsRecipe } from "./recipes/top-level-imports.js";
import packageJson from "../package.json" with { type: "json" };

createCodemodCLI({
	name: "uaa-authentication-client-codemod",
	version: packageJson.version,
	description:
		"Codemod tooling for assisting migrations of A12 Uaa Authentication Client",
	recipes: [topLevelImportsRecipe]
});