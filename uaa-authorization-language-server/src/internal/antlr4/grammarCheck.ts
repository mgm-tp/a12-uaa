// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import * as antlr from "antlr4ng";
import { CharStream, CommonTokenStream, ParseTreeWalker } from "antlr4ng";
import { ASTNode, TextDocument } from "vscode-json-languageservice";
import { Diagnostic } from "vscode-languageserver";

import { UaaExpressionListener } from "./uaaExpressionListener.js";
import { SpringExpressionsLexer } from "./generated/spring/SpringExpressionsLexer.js";
import { SpringExpressionsParser } from "./generated/spring/SpringExpressionsParser.js";
import { PropertyReferencesLexer } from "./generated/reference/PropertyReferencesLexer.js";
import { PropertyReferencesParser } from "./generated/reference/PropertyReferencesParser.js";

const initializeListener = (document: TextDocument, node: ASTNode) => {
	const listener = new UaaExpressionListener();
	const startPosition = document.positionAt(node.offset);

	listener.overallLine = startPosition.line;
	listener.overallColumn = startPosition.character;
	listener.documentOffset = node.offset;

	return listener;
};

const parseGrammar = <
	T extends {
		removeErrorListeners: () => void;
		addErrorListener: (listener: any) => void;
	}
>(
	parser: T,
	listener: UaaExpressionListener,
	parseMethod: () => antlr.ParserRuleContext
): Diagnostic[] => {
	parser.removeErrorListeners();
	parser.addErrorListener(listener);

	try {
		new ParseTreeWalker().walk(listener, parseMethod());
	} catch (error) {
		console.error("Parsing error:", error);
	}

	return listener.getSyntaxErrors();
};

export const springExpressionGrammarCheck = (
	document: TextDocument,
	node: ASTNode,
	content: string
): Diagnostic[] => {
	if (!content) return [];

	const chars = CharStream.fromString(content);
	const lexer = new SpringExpressionsLexer(chars);
	const tokens = new CommonTokenStream(lexer);
	const parser = new SpringExpressionsParser(tokens);
	const listener = initializeListener(document, node);
	return parseGrammar(parser, listener, () => parser.expression());
};

export const propertyReferenceGrammarCheck = (
	document: TextDocument,
	node: ASTNode,
	content: string
): Diagnostic[] => {
	if (!content) return [];

	const chars = CharStream.fromString(content);
	const lexer = new PropertyReferencesLexer(chars);
	const tokens = new CommonTokenStream(lexer);
	const parser = new PropertyReferencesParser(tokens);
	const listener = initializeListener(document, node);

	return parseGrammar(parser, listener, () => parser.references());
};
