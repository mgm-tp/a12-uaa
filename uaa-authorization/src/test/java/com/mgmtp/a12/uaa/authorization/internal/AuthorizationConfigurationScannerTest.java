// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.internal;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.prepost.PreAuthorize;

@ExtendWith(MockitoExtension.class)
@AuthorizationConfigurationScannerTest.MockAnnotation("type_annotation")
public class AuthorizationConfigurationScannerTest {

	private AuthorizationConfigurationScanner scanner = new AuthorizationConfigurationScanner(this.getClass().getPackageName());

	@Test
	@MockAnnotation("test")
	void testScanAnnotatedMethods() {
		var methods = scanner.scanAnnotatedMethods(MockAnnotation.class);
		Assertions.assertNotNull(methods);
		Assertions.assertEquals(1, methods.size());
	}

	@Test
	void testScanAnnotatedMethodsWithNoResult() {
		var methods = scanner.scanAnnotatedMethods(PreAuthorize.class);
		Assertions.assertNotNull(methods);
		Assertions.assertEquals(0, methods.size());
	}

	@Test
	void testScanAnnotatedTypes() {
		var classes = scanner.scanAnnotatedTypes(MockAnnotation.class);
		Assertions.assertNotNull(classes);
		Assertions.assertEquals(1, classes.size());
	}

	@Test
	void testScanAnnotatedTypesWithNoResult() {
		var classes = scanner.scanAnnotatedTypes(PreAuthorize.class);
		Assertions.assertNotNull(classes);
		Assertions.assertEquals(0, classes.size());
	}

	@Test
	void testGetAnnotationExpressionOfMethods() {
		var methods = scanner.scanAnnotatedMethods(MockAnnotation.class);
		var expressions = scanner.getAnnotationExpressionsOfMethods(methods, MockAnnotation.class,
			(AuthorizationConfigurationScanner.AnnotationExpressionGetter<MockAnnotation>) MockAnnotation::value);
		Assertions.assertNotNull(expressions);
		Assertions.assertTrue(expressions.contains("test"));
	}

	@Test
	void testGetAnnotationExpressionsOfTypes() {
		var classes = scanner.scanAnnotatedTypes(MockAnnotation.class);
		var expressions = scanner.getAnnotationExpressionsOfTypes(classes, MockAnnotation.class,
			(AuthorizationConfigurationScanner.AnnotationExpressionGetter<MockAnnotation>) MockAnnotation::value);
		Assertions.assertNotNull(expressions);
		Assertions.assertTrue(expressions.contains("type_annotation"));
	}

	@Target({ ElementType.TYPE, ElementType.METHOD })
	@Retention(RetentionPolicy.RUNTIME)
	@interface MockAnnotation {
		String value();
	}
}
