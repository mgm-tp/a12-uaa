// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { testRecipe } from "@com.mgmtp.a12.devtools/codemod";

import { topLevelImportsRecipe } from "../src/recipes/top-level-imports.js";

it("should become top-level imports", async () => {
	const result = await testRecipe(
		topLevelImportsRecipe,
		`
import {
	UaaClient,
	UaaOidcUser,
	UaaSignoutResponse,
} from "@com.mgmtp.a12.uaa/uaa-authentication-client/lib/index.js";
`
	);
	expect(result).toBe(`
import {
	UaaClient,
	UaaOidcUser,
	UaaSignoutResponse,
} from "@com.mgmtp.a12.uaa/uaa-authentication-client";
`);
});
