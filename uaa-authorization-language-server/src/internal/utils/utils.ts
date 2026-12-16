// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import fs from "node:fs";
import path from "node:path";

import {
	JSONDocument,
	LanguageService,
	TextDocument
} from "vscode-json-languageservice";
import { integer } from "vscode-languageserver";

import { MetadataType, JavaClassMetadata } from "../interfaces/metadata.js";

import { getLanguageModelCache } from "./languageModelCache.js";
import { getMetadataClass } from "./node/java/resourceJavaCollector.js";

export const getCurrentWord = (document: TextDocument, offset: integer) => {
	let i = offset - 1;
	const text = document.getText();
	while (i >= 0 && ' \t\n\r\v":{[,]}'.indexOf(text.charAt(i)) === -1) {
		i--;
	}
	return text.substring(i + 1, offset);
};

export function getJSONDocument(
	document: TextDocument,
	languageService: LanguageService
): JSONDocument {
	const jsonDocuments = getLanguageModelCache<JSONDocument>(10, 60, document =>
		languageService.parseJSONDocument(document)
	);
	return jsonDocuments.get(document);
}

export const resolveMetadataClass = (
	normalizedPath: string
): JavaClassMetadata => {
	const resourceFileFound = fs.readFileSync(normalizedPath, {
		encoding: "utf8"
	});
	return getMetadataClass(resourceFileFound);
};

export function loadMetadata(): MetadataType | undefined {
	try {
		const metadataArg = process.argv
			.slice(2)
			.find(arg => arg.startsWith("--metadataPath"));
		if (metadataArg === undefined) {
			return undefined;
		}
		const metadataPath = path.resolve(metadataArg.substring(16));
		const metadataJson = fs.readFileSync(metadataPath, "utf8");
		return JSON.parse(metadataJson) as MetadataType;
	} catch (err) {
		console.error(`Failed to load metadata: ${err}`);
		return undefined;
	}
}
