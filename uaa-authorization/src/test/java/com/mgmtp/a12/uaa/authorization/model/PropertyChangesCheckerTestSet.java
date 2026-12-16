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
public class PropertyChangesCheckerTestSet extends AbstractPropertyChangesCheckerTest<TestResourceSet> {

	@Override
	TestResourceSet createResource(boolean withCollection) {
		TestNestedResourceSet nestedResource = new TestNestedResourceSet("nestedName", "nestedDescription");
		TestNestedResourceSet nestedResourceCollection1 = new TestNestedResourceSet("nestedName1", "nestedDescription1");
		TestNestedResourceSet nestedResourceCollection2 = new TestNestedResourceSet("nestedName2", "nestedDescription2");
		TestResourceSet resource = new TestResourceSet("name", "description", nestedResource);
		if (withCollection) {
			resource
				.addToNestedCollection(nestedResourceCollection1)
				.addToNestedCollection(nestedResourceCollection2);
		}
		return resource;
	}

	@Override
	TestResourceSet createResourceUpdated(boolean withCollection) {
		TestNestedResourceSet nestedResourceUpdated = new TestNestedResourceSet("nestedName", "nestedDescriptionUpdated");
		TestNestedResourceSet nestedResourceCollection1 = new TestNestedResourceSet("nestedName1", "nestedDescription1Updated");
		TestNestedResourceSet nestedResourceCollection2 = new TestNestedResourceSet("nestedName2", "nestedDescription2Updated");
		TestResourceSet resource = new TestResourceSet("name", "descriptionUpdated", nestedResourceUpdated);
		if (withCollection) {
			resource
				.addToNestedCollection(nestedResourceCollection1)
				.addToNestedCollection(nestedResourceCollection2);
		}
		return resource;
	}

	@Override
	TestResourceSet addNestedToNestedObjects(TestResourceSet testResource, String description1, String description2) {

		testResource.getNestedCollection().forEach(nested -> {
			nested.addToNestedCollection(new TestNestedResourceSet("nestedName1", Optional.ofNullable(description1).orElse("nestedDescription1")))
				.addToNestedCollection(new TestNestedResourceSet("nestedName2", Optional.ofNullable(description2).orElse("nestedDescription2")));
		});
		return testResource;
	}

}
