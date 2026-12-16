// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

import java.util.HashSet;
import java.util.Set;

public class TestResourceSet extends TestResource {

	private Set<TestNestedResourceSet> nestedCollection = new HashSet<>();

	public TestResourceSet(String name, String description, TestNestedResource nested) {
		super(name, description, nested);
	}

	public Set<TestNestedResourceSet> getNestedCollection() {
		return nestedCollection;
	}

	public TestResourceSet addToNestedCollection(TestNestedResourceSet nestedRsource) {
		nestedCollection.add(nestedRsource);
		return this;
	}
}
