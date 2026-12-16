// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.spel.internal;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
public class UAABaseSpelSecurityExpressionRootTest {

	@Mock
	private Authentication authentication;
	private UAABaseSpelSecurityExpressionRoot uaaBaseSpelSecurityExpressionRoot;

	@BeforeEach
	void setUp() {
		uaaBaseSpelSecurityExpressionRoot = new UAABaseSpelSecurityExpressionRoot(authentication);
	}

	@Test
	void checkIsResourceNameThrowExeptionWithResourceIsNull() {
		Exception exception = Assertions.assertThrows(Exception.class,
			() -> uaaBaseSpelSecurityExpressionRoot.isResourceName(null, String.class.getName()));
		Assertions.assertEquals(IllegalArgumentException.class, exception.getClass());
		Assertions.assertEquals(
			"No resource object was passed to the [isResourceName] expression which checks the resource against the expected type [java.lang.String]",
			exception.getMessage());
	}

	@Test
	void checkIsResourceNameReturnTrue() {
		boolean result = uaaBaseSpelSecurityExpressionRoot.isResourceName("string", String.class.getName());
		Assertions.assertTrue(result);
	}

	@Test
	void checkIsResourceNameReturnFalse() {
		boolean result = uaaBaseSpelSecurityExpressionRoot.isResourceName(1, String.class.getName());
		Assertions.assertFalse(result);
	}

	@Test
	void checkPrintMessage() {
		boolean result = uaaBaseSpelSecurityExpressionRoot.print("This is message");
		Assertions.assertTrue(result);
	}
}
