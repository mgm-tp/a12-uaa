// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import { ExpressionResult } from "../../../interfaces/nodeJson.js";

export function parseComplexExpressions(
	content: string,
	cursorPosition: number = 0,
	lengthText: number = 0
): ExpressionResult[] {
	const operators: string[] = ["||", "&&"];
	const operatorRegex = new RegExp(
		operators
			.map(op => `${op.replace(/([.*+?^=!:${}()|[\]/\\])/g, "\\$1")}`)
			.join("|"),
		"g"
	);

	let currentIndex = cursorPosition - lengthText;
	const expressionsResults: ExpressionResult[] = [];

	// split content based on operator
	content.split(operatorRegex).forEach(expr => {
		const trimmedExpr = expr.replace(/[",]/g, "").trim();
		const { leading, trailing } = countLeadingAndTrailingCharacters(expr);
		const startIndex = currentIndex + leading;
		const endIndex = startIndex + trimmedExpr.length;
		// check if cursor is in expression
		const isCursorInside =
			cursorPosition >= startIndex && cursorPosition <= endIndex;

		expressionsResults.push({
			expression: trimmedExpr,
			startIndex,
			endIndex,
			isCursorInside
		});

		// update currentIndex, plus the length of operator
		currentIndex = endIndex + trailing + 2;
	});
	return expressionsResults;
}

function countLeadingAndTrailingCharacters(input: string): {
	leading: number;
	trailing: number;
} {
	// find the position of first character
	const leadingMatch = input.match(/[^a-zA-Z]*([a-zA-Z])/);
	const leading = leadingMatch ? leadingMatch[0].length - 1 : 0;

	// find the position of last character
	const trailingMatch = input.match(/([a-zA-Z])[^a-zA-Z]*$/);
	const trailing = trailingMatch ? input.length - trailingMatch.index! - 1 : 0;

	return { leading, trailing };
}
