// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

import java.util.LinkedList;
import java.util.List;

public class TestNestedResourceSet extends TestNestedResource {

	private List<TestNestedResourceSet> nestedCollection = new LinkedList<>();

	public TestNestedResourceSet(String nestedName, String nestedDescription) {
		super(nestedName, nestedDescription);
	}

	public List<TestNestedResourceSet> getNestedCollection() {
		return nestedCollection;
	}

	public TestNestedResourceSet addToNestedCollection(TestNestedResourceSet nestedResource) {
		nestedCollection.add(nestedResource);
		return this;
	}
}
