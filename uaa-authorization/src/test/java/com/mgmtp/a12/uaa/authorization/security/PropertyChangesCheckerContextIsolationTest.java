// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.javers.core.diff.changetype.PropertyChangeMetadata;
import org.javers.core.diff.changetype.ValueChange;
import org.javers.core.diff.custom.CustomPropertyComparator;
import org.javers.core.metamodel.property.Property;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import com.mgmtp.a12.uaa.authorization.AuthorizationDefinitionRepository;
import com.mgmtp.a12.uaa.authorization.model.PropertyPermission;

/**
 * Every {@link PropertyChangesChecker} (one per Spring application context) must use its own
 * {@link CustomPropertyComparator}s and must not keep using the beans of a previous, already closed application context.
 */
class PropertyChangesCheckerContextIsolationTest {

	@Test
	void checkerOfNewContextDoesNotUseComparatorOfClosedContext() {
		ContextBoundComparator firstContextComparator = new ContextBoundComparator();
		createChecker(firstContextComparator);
		// simulates @DirtiesContext: the first application context and its beans are closed
		firstContextComparator.close();

		ContextBoundComparator secondContextComparator = new ContextBoundComparator();
		PropertyChangesChecker secondContextChecker = createChecker(secondContextComparator);

		Assertions.assertDoesNotThrow(() -> secondContextChecker.checkPropertyPermissionForChanges(
			new Resource(new Payload("old")), new Resource(new Payload("new")), new PropertyPermission()));
		Assertions.assertEquals(0, firstContextComparator.invocations);
		Assertions.assertEquals(1, secondContextComparator.invocations);
	}

	private static PropertyChangesChecker createChecker(CustomPropertyComparator<?, ?> comparator) {
		AuthorizationDefinitionRepository repository = Mockito.mock(AuthorizationDefinitionRepository.class);
		Mockito.when(repository.getPropertyRightsByNames(Mockito.any())).thenReturn(Collections.emptySet());

		PropertyChangesChecker checker = new PropertyChangesChecker(Collections.emptyList());
		ReflectionTestUtils.setField(checker, "authorizationDefinitionRepository", repository);
		ReflectionTestUtils.setField(checker, "propertyChangeConverters", Optional.empty());
		ReflectionTestUtils.setField(checker, "propertyComparators", Optional.of(List.of(comparator)));
		ReflectionTestUtils.setField(checker, "resourceConverter", Optional.empty());
		checker.initJavers();
		return checker;
	}

	/**
	 * Mimics a comparator bean (e.g. {@code DocumentV2Comparator}) whose dependencies become unusable once its application context is closed.
	 */
	static class ContextBoundComparator implements CustomPropertyComparator<Payload, ValueChange> {

		private boolean closed;
		private int invocations;

		void close() {
			closed = true;
		}

		@Override
		public Optional<ValueChange> compare(Payload left, Payload right, PropertyChangeMetadata metadata, Property property) {
			if (closed) {
				throw new IllegalStateException("Application context of this comparator is already closed");
			}
			invocations++;
			return equals(left, right) ? Optional.empty() : Optional.of(new ValueChange(metadata, left.value, right.value));
		}

		@Override
		public boolean equals(Payload a, Payload b) {
			return Objects.equals(a.value, b.value);
		}

		@Override
		public String toString(Payload value) {
			return value.value;
		}
	}

	static class Resource {
		private final Payload payload;

		Resource(Payload payload) {
			this.payload = payload;
		}
	}

	static class Payload {
		private final String value;

		Payload(String value) {
			this.value = value;
		}
	}
}
