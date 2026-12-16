// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import notice from "eslint-plugin-notice";
import typedReduxSaga from "@jambit/eslint-plugin-typed-redux-saga";
import mochaPlugin from "eslint-plugin-mocha";

import { strict as devtoolsStrict } from "@com.mgmtp.a12.devtools/eslint-config";

/** @type { import("eslint").Linter.Config[] } */
export default [
	...devtoolsStrict,
	mochaPlugin.configs.flat.recommended,
	{
		name: "uaa/ignores",
		ignores: ["**/lib/", "**/build/", "**/silent_renew.js"]
	},
	{
		name: "uaa/general",
		languageOptions: {
			parserOptions: {
				tsconfigRootDir: import.meta.dirname
			}
		},
		plugins: {
			notice,
			"typed-redux-saga": typedReduxSaga
		},
		rules: {
			"@typescript-eslint/no-namespace": "off",
			"@typescript-eslint/no-empty-object-type": "off",
			"@typescript-eslint/no-invalid-void-type": "off",
			"@typescript-eslint/no-explicit-any": "warn",
			"no-restricted-imports": [
				"error",
				{
					patterns: [
						"@com.mgmtp.a12*/**/internal/**",
						"@com.mgmtp.a12*/**/src/**"
					]
				}
			],

			"no-implicit-coercion": "off",
			"default-param-last": ["warn"],
			complexity: ["error", { max: 25 }],
			"no-underscore-dangle": [
				"error",
				{ allowAfterThis: true, allow: ["_roles"] }
			],
			"no-warning-comments": 0,
			"max-nested-callbacks": ["error", 3],
			"no-unused-vars": "off",
			"@typescript-eslint/no-unused-vars": [
				"error",
				{ vars: "all", args: "none", ignoreRestSiblings: true }
			],
			camelcase: ["warn"],
			"mocha/max-top-level-suites": ["warn", { limit: 2 }],
			"notice/notice": [
				"error",
				{
					templateFile: "license/copyright.js"
				}
			],

			// old overrides
			"no-shadow": "off",
			"no-undef": "off",
			"@typescript-eslint/no-use-before-define": "off",
			"no-use-before-define": "off",

			"typed-redux-saga/delegate-effects": "error",
			"typed-redux-saga/use-typed-effects": "error",
			"react/react-in-jsx-scope": "off"
		}
	},
	{
		name: "uaa/test",
		files: ["test/**"],
		rules: {
			"@typescript-eslint/ban-ts-comment": "off",
			"@typescript-eslint/no-non-null-assertion": "off"
		}
	}
];
