// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
	Connection,
	Range,
	TextDocument,
	TextEdit
} from "vscode-languageserver";

export async function onSaveHandler(
	document: TextDocument,
	connection: Connection
) {
	try {
		const originalText = document.getText();
		if (!originalText.trim()) {
			return;
		}

		let jsonData: any;
		try {
			jsonData = JSON.parse(originalText);
		} catch (parseError) {
			connection.console.warn("File JSON is invalid.");
			return;
		}

		let newText = JSON.stringify(jsonData, null, 2);

		if (!newText.endsWith("\n")) {
			newText += "\n";
		}

		const fullRange = Range.create(
			document.positionAt(0),
			document.positionAt(originalText.length)
		);

		const edit: TextEdit = {
			range: fullRange,
			newText
		};

		await connection.workspace.applyEdit({
			changes: {
				[document.uri]: [edit]
			}
		});
	} catch (error) {
		connection.console.error(`Error while formatting JSON: ${error}`);
	}
}
