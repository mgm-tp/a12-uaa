// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

import java.util.HashMap;
import java.util.Map;

public class TestResourceMap extends TestResource {

	private Map<String, TestNestedResourceList> nestedCollection = new HashMap<>();

	public TestResourceMap(String name, String description, TestNestedResource nested) {
		super(name, description, nested);
	}

	public Map<String, TestNestedResourceList> getNestedCollection() {
		return nestedCollection;
	}

	public TestResourceMap addToNestedMap(String key, TestNestedResourceList nestedResource) {
		nestedCollection.put(key, nestedResource);
		return this;
	}

}