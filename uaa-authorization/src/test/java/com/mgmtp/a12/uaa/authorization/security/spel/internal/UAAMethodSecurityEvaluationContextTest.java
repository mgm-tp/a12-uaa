// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.spel.internal;

import java.lang.reflect.Method;

import org.aopalliance.intercept.MethodInvocation;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.BDDMockito;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.security.core.Authentication;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class UAAMethodSecurityEvaluationContextTest {

	private UAAMethodSecurityEvaluationContext uaaEvaluationContext;
	@Mock
	private Authentication authentication;
	@Mock
	private MethodInvocation methodInvocation;
	@Mock
	private ParameterNameDiscoverer parameterNameDiscoverer;

	@BeforeEach
	void setUp() throws NoSuchMethodException {
		BDDMockito.given(methodInvocation.getMethod()).willReturn(String.class.getMethod("toString"));
		BDDMockito.given(methodInvocation.getThis()).willReturn(this);
		BDDMockito.given(methodInvocation.getArguments()).willReturn(new Object[] {});
		uaaEvaluationContext = new UAAMethodSecurityEvaluationContext(methodInvocation, parameterNameDiscoverer);
	}

	@Test
	void checkLookupVariableReturnNull() {
		Object result = uaaEvaluationContext.lookupVariable("resource");
		Assertions.assertNull(result);
	}

	@Test
	void checkLookupVariableReturnData() {
		uaaEvaluationContext.setVariable("resource", "data");
		Object result = uaaEvaluationContext.lookupVariable("resource");
		Assertions.assertEquals("data", result);
	}

	@Test
	void checkLookupVariableReturnDataWithParams() {
		BDDMockito.given(methodInvocation.getArguments()).willReturn(new Object[] { "data" });
		BDDMockito.given(parameterNameDiscoverer.getParameterNames(ArgumentMatchers.any(Method.class))).willReturn(new String[] { "resource" });
		Object result = uaaEvaluationContext.lookupVariable("resource");
		Assertions.assertEquals("data", result);
	}
}