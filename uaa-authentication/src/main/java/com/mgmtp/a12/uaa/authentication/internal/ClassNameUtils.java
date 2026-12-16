// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.internal;

import java.util.Optional;

import org.apache.commons.lang3.ClassUtils;

public class ClassNameUtils {

	private ClassNameUtils() {
	}

	public static String resolveShortClassName(Optional<?> object) {
		return object.map(ClassUtils::getSimpleName).orElse("NONE");
	}

	public static String resolveShortClassNameFromObject(Object object) {
		return resolveShortClassName(Optional.of(object));
	}

}
