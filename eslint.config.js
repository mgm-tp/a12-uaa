// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import Path from "node:path";
import Fs from "node:fs/promises";

import notice from "eslint-plugin-notice";
import stylistic from "@stylistic/eslint-plugin";
import { fixupPluginRules } from "@eslint/compat";
import unusedImports from "eslint-plugin-unused-imports";
import typedReduxSaga from "@jambit/eslint-plugin-typed-redux-saga";

import { reactStrict as devtoolsReactStrict } from "@com.mgmtp.a12.devtools/eslint-config";

/**
 * @param { import("eslint").Eslint.Plugin } plugin
 */
function injectRuleSchema(plugin) {
	const fixupPlugin = fixupPluginRules(plugin);
	const newRules = Object.fromEntries(
		Object.entries(fixupPlugin.rules).map(([ruleName, rule]) => [
			ruleName,
			{ ...rule, meta: { ...rule.meta, schema: false } }
		])
	);

	return { ...fixupPlugin, rules: newRules };
}

const rawLicense = await Fs.readFile(Path.join(import.meta.dirname, "license-template", "license-header.txt"), "utf-8");
const license =
	rawLicense
		.replace(/\r?\n$/, "")
		.split(/\r?\n/)
		.map((line) => `// ${line}`)
		.join("\n") + "\n";

/** @type { import("eslint").Linter.Config[] } */
export default [
	...devtoolsReactStrict,
	{
		name: "uaa/ignores",
		ignores: [
			"**/lib/",
			"**/dist/",
			"**/build/",
			"**/target/",
			"**/typedoc/",
			"**/coverage/",
			"**/resources/",
			"**/generated/",
			"**/*.js",
			"**/*.mjs",
			"asciidoc/**",
			"devapps/deployment/**",
			"devapps/uaa-example-app/**",
			"devapps/uaa-example-helm/**",
			"devapps/uaa-example-rest-client/**",
			"devapps/uaa-example-server-side-rendering/**",
			"devapps/**/vite.config.ts",
			"jenkins/**",
			"gradle/**",
			"config/**",
			"performance-test/**",
			"uaa-regression-tests/**",
			"uaa-authorization-language-server/**"
		]
	},
	{
		name: "uaa/general",
		languageOptions: {
			parserOptions: {
				project: "tsconfig.json",
				tsconfigRootDir: import.meta.dirname
			}
		},
		linterOptions: {
			reportUnusedDisableDirectives: "off"
		},
		plugins: {
			notice,
			stylistic,
			"unused-imports": unusedImports,
			"typed-redux-saga": typedReduxSaga
		},
		rules: {
			"@typescript-eslint/no-namespace": "off",
			"@typescript-eslint/no-empty-object-type": "off",
			"@typescript-eslint/no-empty-function": "warn",
			"@typescript-eslint/no-explicit-any": "warn",
			"@typescript-eslint/no-unused-vars": ["warn", { vars: "all", args: "none", ignoreRestSiblings: true }],
			curly: "error",
			"no-inner-declarations": "off",
			"react/display-name": "off",
			"react/prop-types": "off",
			"react/react-in-jsx-scope": "off",
			"notice/notice": [
				"error",
				{
					template: license,
					onNonMatchingHeader: "replace",
					// leave room for CRLF line endings and a leading "#!" shebang line
					chars: license.length + 100
				}
			],
			eqeqeq: "error",
			"no-console": "error",
			"import/order": "off",
			"import/no-extraneous-dependencies": "error",
			"unused-imports/no-unused-imports": "off",
			"no-restricted-imports": [
				"error",
				{
					patterns: ["@com.mgmtp.a12*/**/internal/**", "@com.mgmtp.a12*/**/src/**"]
				}
			],

			"no-implicit-coercion": "off",
			"default-param-last": ["warn"],
			complexity: ["error", { max: 25 }],
			"no-underscore-dangle": ["error", { allowAfterThis: true, allow: ["_roles"] }],
			"no-warning-comments": 0,
			"max-nested-callbacks": ["error", 3],

			"no-shadow": "off",
			"no-undef": "off",
			"@typescript-eslint/no-use-before-define": "off",
			"no-use-before-define": "off",

			"typed-redux-saga/delegate-effects": "error",
			"typed-redux-saga/use-typed-effects": "error",

			"@typescript-eslint/consistent-type-imports": "off",
			"stylistic/padding-line-between-statements": "off"
		}
	},
	{
		name: "uaa/test",
		files: ["**/test/**"],
		rules: {
			"@typescript-eslint/ban-ts-comment": "off",
			"@typescript-eslint/no-non-null-assertion": "off",
			"import/no-extraneous-dependencies": ["error", { devDependencies: true }],
			"no-console": "off",
			"no-restricted-imports": [
				"error",
				{
					patterns: ["@com.mgmtp.a12*/**/internal/**", "@com.mgmtp.a12*/**/src/**"]
				}
			]
		}
	},
	{
		name: "uaa/scripts",
		files: ["**/scripts/**", "**/*Main.ts", "**/utils/runner.ts", "**/utils/utils.ts"],
		rules: {
			"no-console": "off",
			"import/no-extraneous-dependencies": "off",
			"@typescript-eslint/no-require-imports": "off"
		}
	},
	{
		name: "uaa/devapps",
		files: ["devapps/**"],
		rules: {
			"no-console": "off",
			"no-underscore-dangle": "off"
		}
	}
];
