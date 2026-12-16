// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.property.internal;

import java.util.LinkedList;
import java.util.List;

public class PropertyTree {

	private String propertyName;
	private List<PropertyTree> childrens = new LinkedList<>();

	public PropertyTree(String propertyName) {
		this.propertyName = propertyName;
	}

	public PropertyTree getChild(String propertyName) {
		return childrens.stream()
			.filter(child -> child.getPropertyName().equals(propertyName))
			.findFirst()
			.orElse(null);
	}

	public void addChild(PropertyTree children) {
		childrens.add(children);
	}

	public String getPropertyName() {
		return propertyName;
	}

	public List<PropertyTree> getChildrens() {
		return childrens;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((propertyName == null) ? 0 : propertyName.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		PropertyTree other = (PropertyTree) obj;
		if (propertyName == null) {
			if (other.propertyName != null)
				return false;
		} else if (!propertyName.equals(other.propertyName))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "PropertyPermission [propertyName=" + propertyName + ", childrens=" + childrens + "]";
	}

}