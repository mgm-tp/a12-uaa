// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

abstract class TestNestedResource {

	private String nestedName;
	private String nestedDescription;

	public TestNestedResource(String nestedName, String nestedDescription) {
		super();
		this.nestedName = nestedName;
		this.nestedDescription = nestedDescription;
	}

	public String getnestedName() {
		return nestedName;
	}

	public String getNestedDescription() {
		return nestedDescription;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((nestedName == null) ? 0 : nestedName.hashCode());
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
		TestNestedResource other = (TestNestedResource) obj;
		if (nestedName == null) {
			if (other.nestedName != null)
				return false;
		} else if (!nestedName.equals(other.nestedName))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "NestedResource [nestedName=" + nestedName + ", nestedDescription=" + nestedDescription + "]";
	}
}