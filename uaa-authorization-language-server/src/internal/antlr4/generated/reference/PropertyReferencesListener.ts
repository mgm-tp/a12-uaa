// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

// Generated from ./src/internal/antlr4/generated/g4/PropertyReferences.g4 by ANTLR 4.13.1

import {
	ErrorNode,
	ParseTreeListener,
	ParserRuleContext,
	TerminalNode
} from "antlr4ng";

import { ReferencesContext } from "./PropertyReferencesParser.js";
import { StringReferencesContext } from "./PropertyReferencesParser.js";
import { SentencesContext } from "./PropertyReferencesParser.js";

/**
 * This interface defines a complete listener for a parse tree produced by
 * `PropertyReferencesParser`.
 */
export class PropertyReferencesListener implements ParseTreeListener {
	/**
	 * Enter a parse tree produced by `PropertyReferencesParser.references`.
	 * @param ctx the parse tree
	 */
	enterReferences?: (ctx: ReferencesContext) => void;
	/**
	 * Exit a parse tree produced by `PropertyReferencesParser.references`.
	 * @param ctx the parse tree
	 */
	exitReferences?: (ctx: ReferencesContext) => void;
	/**
	 * Enter a parse tree produced by `PropertyReferencesParser.stringReferences`.
	 * @param ctx the parse tree
	 */
	enterStringReferences?: (ctx: StringReferencesContext) => void;
	/**
	 * Exit a parse tree produced by `PropertyReferencesParser.stringReferences`.
	 * @param ctx the parse tree
	 */
	exitStringReferences?: (ctx: StringReferencesContext) => void;
	/**
	 * Enter a parse tree produced by `PropertyReferencesParser.sentences`.
	 * @param ctx the parse tree
	 */
	enterSentences?: (ctx: SentencesContext) => void;
	/**
	 * Exit a parse tree produced by `PropertyReferencesParser.sentences`.
	 * @param ctx the parse tree
	 */
	exitSentences?: (ctx: SentencesContext) => void;

	visitTerminal(node: TerminalNode): void {}
	visitErrorNode(node: ErrorNode): void {}
	enterEveryRule(node: ParserRuleContext): void {}
	exitEveryRule(node: ParserRuleContext): void {}
}
