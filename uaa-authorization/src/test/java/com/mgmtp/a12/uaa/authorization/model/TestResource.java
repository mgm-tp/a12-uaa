// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

abstract class TestResource {

	private String name;
	private String description;
	private TestNestedResource nested;

	public TestResource(String name, String description, TestNestedResource nested) {
		this.name = name;
		this.description = description;
		this.nested = nested;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public TestNestedResource getNested() {
		return nested;
	}

	@Override
	public String toString() {
		return "TestResource [name=" + name + ", description=" + description + ", nested=" + nested + "]";
	}

}