// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

import {
	AUTHORIZATION_TYPE,
	POLICY_TYPE,
	PROPERTY_REFS,
	PROPERTY_RIGHT_TYPE,
	REPOSITORY_TYPE
} from "../../../constants/authorization.js";

export class ContextValidator {
	private constructor() {}

	static isInPolicyRefsContext(text: string): boolean {
		return text === PROPERTY_REFS.POLICY_REFS;
	}

	static isInRepositoryRefsContext(text: string): boolean {
		return text === PROPERTY_REFS.REPOSITORY_REFS;
	}

	static isInRightsRefsContext(text: string): boolean {
		return text === PROPERTY_REFS.RIGHTS_REFS;
	}

	static isInNameOfPolicyContext(text: string[]): boolean {
		return (
			text[1] === AUTHORIZATION_TYPE.POLICES && text[0] === POLICY_TYPE.NAME
		);
	}

	static isInNameOfRepositoryContext(text: string[]): boolean {
		return (
			text[1] === AUTHORIZATION_TYPE.REPOSITORY_POLICIES &&
			text[0] === REPOSITORY_TYPE.NAME
		);
	}

	static isInNameOfRightContext(text: string[]): boolean {
		return (
			text[1] === AUTHORIZATION_TYPE.PROPERTY_RIGHTS &&
			text[0] === PROPERTY_RIGHT_TYPE.NAME
		);
	}
}
