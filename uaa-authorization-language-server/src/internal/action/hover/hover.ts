// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
	CancellationToken,
	TextDocumentPositionParams,
	TextDocuments
} from "vscode-languageserver";
import { LanguageService, TextDocument } from "vscode-json-languageservice";

import { runSafeAsync } from "../../utils/runner.js";
import { getJSONDocument } from "../../utils/utils.js";
import { RuntimeEnvironment } from "../../interfaces/server.js";

export const onHoverHandler =
	(
		documents: TextDocuments<TextDocument>,
		languageService: LanguageService,
		runtime: RuntimeEnvironment
	) =>
	(
		textDocumentPositionParams: TextDocumentPositionParams,
		token: CancellationToken
	) => {
		return runSafeAsync(
			runtime,
			async () => {
				const document = documents.get(
					textDocumentPositionParams.textDocument.uri
				);
				if (document) {
					const jsonDocument = getJSONDocument(document, languageService);
					return languageService.doHover(
						document,
						textDocumentPositionParams.position,
						jsonDocument
					);
				}
				return null;
			},
			null,
			`Error while computing hover for ${textDocumentPositionParams.textDocument.uri}`,
			token
		);
	};
