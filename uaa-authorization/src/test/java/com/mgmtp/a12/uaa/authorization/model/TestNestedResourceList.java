// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

import java.util.LinkedList;
import java.util.List;

class TestNestedResourceList extends TestNestedResource {

	private List<TestNestedResource> nestedCollection = new LinkedList<>();

	public TestNestedResourceList(String nestedName, String nestedDescription) {
		super(nestedName, nestedDescription);
	}

	public List<TestNestedResource> getNestedCollection() {
		return nestedCollection;
	}

	public TestNestedResourceList addToNestedCollection(TestNestedResource nestedResource) {
		nestedCollection.add(nestedResource);
		return this;
	}
}