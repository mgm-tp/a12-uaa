// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.model;

import java.util.Optional;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class PropertyChangesCheckerTestList extends AbstractPropertyChangesCheckerTest<TestResourceList> {

	@Override
	TestResourceList addNestedToNestedObjects(TestResourceList testResource, String description1, String description2) {
		testResource.getNestedCollection().forEach(nested -> {
			nested
				.addToNestedCollection(new TestNestedResourceList("nestedName1", Optional.ofNullable(description1).orElse("nestedDescription1")))
				.addToNestedCollection(new TestNestedResourceList("nestedName2", Optional.ofNullable(description2).orElse("nestedDescription2")));
		});
		return testResource;
	}

	@Override
	TestResourceList createResource(boolean withCollection) {
		TestNestedResourceList nestedResource = new TestNestedResourceList("nestedName", "nestedDescription");
		TestNestedResourceList nestedResourceCollection1 = new TestNestedResourceList("nestedName1", "nestedDescription1");
		TestNestedResourceList nestedResourceCollection2 = new TestNestedResourceList("nestedName2", "nestedDescription2");
		TestResourceList resource = new TestResourceList("name", "description", nestedResource);
		if (withCollection) {
			resource
				.addToNestedCollection(nestedResourceCollection1)
				.addToNestedCollection(nestedResourceCollection2);
		}
		return resource;
	}

	@Override
	TestResourceList createResourceUpdated(boolean withCollection) {
		TestNestedResourceList nestedResourceUpdated = new TestNestedResourceList("nestedName", "nestedDescriptionUpdated");
		TestNestedResourceList nestedResourceCollection1 = new TestNestedResourceList("nestedName1", "nestedDescription1Updated");
		TestNestedResourceList nestedResourceCollection2 = new TestNestedResourceList("nestedName2", "nestedDescription2Updated");
		TestResourceList resource = new TestResourceList("name", "descriptionUpdated", nestedResourceUpdated);
		if (withCollection) {
			resource
				.addToNestedCollection(nestedResourceCollection1)
				.addToNestedCollection(nestedResourceCollection2);
		}
		return resource;
	}

}
