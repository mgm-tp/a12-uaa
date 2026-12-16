// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

import java.util.LinkedList;
import java.util.List;

public class TestResourceList extends TestResource {

	private List<TestNestedResourceList> nestedCollection = new LinkedList<>();

	public TestResourceList(String name, String description, TestNestedResource nested) {
		super(name, description, nested);
	}

	public List<TestNestedResourceList> getNestedCollection() {
		return nestedCollection;
	}

	public TestResourceList addToNestedCollection(TestNestedResourceList nestedResource) {
		nestedCollection.add(nestedResource);
		return this;
	}

}