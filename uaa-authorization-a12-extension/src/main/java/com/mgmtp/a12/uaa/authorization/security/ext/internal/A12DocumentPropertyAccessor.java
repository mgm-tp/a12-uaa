// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.ext.internal;

import java.util.Optional;

import org.springframework.expression.AccessException;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.PropertyAccessor;
import org.springframework.expression.TypedValue;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.kernel.md.document.apiV2.immutable.DocumentV2;
import com.mgmtp.a12.kernel.md.document.apiV2.immutable.GroupInstanceV2;

@Component
public class A12DocumentPropertyAccessor implements PropertyAccessor {

	@Override
	public Class<?>[] getSpecificTargetClasses() {
		return null;
	}

	@Override
	public boolean canRead(EvaluationContext context, Object target, String name) throws AccessException {
		// documentV2
		if (target instanceof DocumentV2 documentV2) {
			return Optional.ofNullable(documentV2.group(name))
				.map(groupInstanceV2 -> true)
				.orElseGet(() -> Optional.ofNullable(documentV2.fieldValue(name)).isPresent());
		}

		if (target instanceof GroupInstanceV2 groupInstanceV2) {
			return Optional.ofNullable(groupInstanceV2.group(name))
				.map(gr -> true)
				.orElseGet(() -> Optional.ofNullable(groupInstanceV2.fieldValue(name)).isPresent());
		}
		return false;
	}

	@Override
	public TypedValue read(EvaluationContext context, Object target, String name) throws AccessException {
		// documentV2
		if (target instanceof DocumentV2 documentV2) {
			return Optional.ofNullable(documentV2.group(name))
				.map(TypedValue::new)
				.orElseGet(() -> Optional.ofNullable(documentV2.fieldValue(name))
					.map(TypedValue::new)
					.orElse(null));
		}

		if (target instanceof GroupInstanceV2 groupInstanceV2) {
			return Optional.ofNullable(groupInstanceV2.group(name))
				.map(TypedValue::new)
				.orElseGet(() -> Optional.ofNullable(groupInstanceV2.fieldValue(name))
					.map(TypedValue::new)
					.orElse(null));
		}
		return null;
	}

	@Override
	public boolean canWrite(EvaluationContext context, Object target, String name) {
		return false;
	}

	@Override
	public void write(EvaluationContext context, Object target, String name, Object newValue) {

	}

}
