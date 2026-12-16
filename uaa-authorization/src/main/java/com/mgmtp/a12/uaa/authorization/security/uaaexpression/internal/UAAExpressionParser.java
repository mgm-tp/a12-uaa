// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.uaaexpression.internal;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Stream;

public class UAAExpressionParser {
	private final static String BOOLEAN_OPERATOR_PATTERN = "[\\(\\)]+|(\\|\\|)+|(\\&\\&)+|(\\!)+";

	public static String booleanOperatorParse(String template, Function<String, Boolean> executor) {
		AtomicReference<String> templateAtomic = new AtomicReference<>(template);
		Stream.of(template.split(BOOLEAN_OPERATOR_PATTERN))
			.map(String::trim)
			.filter(token -> !token.isEmpty())
			.forEach(token -> templateAtomic.getAndUpdate(resolvedTemplate ->
				resolvedTemplate.replace(token, "(%s)".formatted(executor.apply(token)))));
		return templateAtomic.get();
	}

	private UAAExpressionParser() {
	}
}
