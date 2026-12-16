// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.schema.internal;

import java.util.HashMap;
import java.util.Map;

public enum ExpressionType {
	NONE("none"),
	UAA_EXPRESSION("UAAExpression"),
	SPRING_EXPRESSION_LANGUAGE("SpEL");

	private final String value;

	private static final Map<String, ExpressionType> CONSTANTS = new HashMap<>();

	static {
		for (ExpressionType c : values()) {
			CONSTANTS.put(c.value, c);
		}
	}

	ExpressionType(String value) {
		this.value = value;
	}

	public static ExpressionType fromValue(String value) {
		ExpressionType constant = CONSTANTS.get(value);
		if (constant == null) {
			throw new IllegalArgumentException("The value [%s] is not a known expression type, the accepted values are %s"
				.formatted(value, CONSTANTS.keySet()));
		} else {
			return constant;
		}
	}

	public String getValue() {
		return value;
	}
}
