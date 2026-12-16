// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { type Recipe, migrateImports, type ImportMigrationConfiguration } from "@com.mgmtp.a12.devtools/codemod";

const packageName = "@com.mgmtp.a12.uaa/uaa-authentication-client";

const migrationConfig: ImportMigrationConfiguration = {
	pathMigrations: [
		{
			from: `${packageName}/lib/**/*.js`,
			to: packageName
		}
	]
};

export const topLevelImportsRecipe: Recipe = {
	metadata: {
		id: "top-level-imports",
		description: "Migrates imports from deep paths to top-level imports",
		supportedVersions: "^9.3.0"
	},

	execute(project): void {
		const sourceFiles = project.getSourceFiles();

		for (const sourceFile of sourceFiles) {
			migrateImports(sourceFile, migrationConfig);
		}
	}
};