// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.property.internal;

import java.util.Collection;
import java.util.Optional;

import org.apache.commons.lang3.StringUtils;

public class AccessiblePropertiesFactory {

	private static final String SEPARATOR = ".";

	public static PropertyTreeRoot createPropertyPermissions(Collection<String> permissions, Collection<String> masking) {
		PropertyTreeRoot root = new PropertyTreeRoot(masking, permissions);
		permissions.forEach(permission -> {
			createPropertyPermission(permission, root);
		});
		return root;
	}

	static private PropertyTree createPropertyPermission(String permission, PropertyTree parent) {
		String propertyName = StringUtils.substringBefore(permission, SEPARATOR);
		String remaining = StringUtils.substringAfter(permission, SEPARATOR);
		PropertyTree child = Optional.ofNullable(parent.getChild(propertyName)).orElseGet(() -> {
			PropertyTree newChild = new PropertyTree(propertyName);
			parent.addChild(newChild);
			return newChild;
		});
		if (StringUtils.isNotBlank(remaining)) {
			createPropertyPermission(remaining, child);
		}
		return child;
	}

}
