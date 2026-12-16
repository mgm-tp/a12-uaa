// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.property.internal;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import org.springframework.expression.spel.support.ReflectivePropertyAccessor;

public class UaaPropertyAccessor extends ReflectivePropertyAccessor {

	public UaaPropertyAccessor(boolean allowWrite) {
		super(allowWrite);
	}

	@Override
	protected Field findField(String name, Class<?> clazz, boolean mustBeStatic) {
		Field[] fields = clazz.getDeclaredFields();
		for (Field field : fields) {
			if (field.getName().equals(name) && (!mustBeStatic || Modifier.isStatic(field.getModifiers()))) {
				return field;
			}
		}
		return null;
	}
}
