// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.security.spel.internal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.aopalliance.intercept.MethodInvocation;
import org.javers.core.diff.custom.CustomPropertyComparator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.expression.PropertyAccessor;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.security.core.Authentication;

import com.mgmtp.a12.uaa.authorization.AuthorizationContext;
import com.mgmtp.a12.uaa.authorization.AuthorizationContextHolder;
import com.mgmtp.a12.uaa.authorization.AuthorizationDefinitionRepository;
import com.mgmtp.a12.uaa.authorization.property.PropertyChangePathConverter;
import com.mgmtp.a12.uaa.authorization.property.internal.PropertyChangeConverter;
import com.mgmtp.a12.uaa.authorization.property.internal.PropertyRightsValidator;
import com.mgmtp.a12.uaa.authorization.property.internal.ResourceConverter;
import com.mgmtp.a12.uaa.authorization.security.DataMasking;
import com.mgmtp.a12.uaa.authorization.security.PropertyChangesChecker;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class UAAMethodSecurityExpressionHandlerTest {

	private UAAMethodSecurityExpressionHandler expressionHandler;
	@Mock
	private PropertyAccessor propertyAccessor;
	@Mock
	private AuthorizationDefinitionRepository authorizationDefinitionRepository;
	@Mock
	private Authentication authentication;
	@Mock
	private MethodInvocation methodInvocation;
	@Mock
	private PropertyRightsValidator propertyPermissionValidator;
	@Mock
	private DataMasking dataMasking;
	@Spy
	private Optional<ResourceConverter> resourceConverter = Optional.empty();
	@Spy
	private Optional<List<CustomPropertyComparator>> propertyComparators = Optional.empty();
	@Spy
	private Optional<List<PropertyChangePathConverter>> propertyChangeConverters = Optional.of(Arrays.asList(new PropertyChangeConverter()));
	@InjectMocks
	private PropertyChangesChecker propertyChangesChecker = new PropertyChangesChecker(Arrays.asList("com.mgmtp"));

	@BeforeEach
	void setUp() throws Exception {
		List<PropertyAccessor> propertyAccessors = new ArrayList<>();
		propertyAccessors.add(propertyAccessor);
		expressionHandler = new UAAMethodSecurityExpressionHandler(propertyAccessors, authorizationDefinitionRepository,
			Collections.emptyList(), propertyPermissionValidator, dataMasking, propertyChangesChecker, Optional.empty());
		BDDMockito.given(methodInvocation.getMethod()).willReturn(String.class.getMethod("toString"));
		BDDMockito.given(methodInvocation.getArguments()).willReturn(new Object[] { "object" });
		BDDMockito.given(methodInvocation.getThis()).willReturn(this);
	}

	@AfterAll
	static void tearDown() {
		AuthorizationContext authorizationContext = AuthorizationContextHolder.getContext();
		while (authorizationContext.popContext() != null) {
		}
		authorizationContext.setExecutionEnvironment(null);
	}

	@Test
	void checkCreateSecurityExpressionRootReturnNull() {
		Assertions.assertNull(expressionHandler.createSecurityExpressionRoot(authentication, methodInvocation));
	}

	@Test
	void checkCreateEvaluationContextInternalThrowErrorWhenMiIsNull() {
		Exception exception = Assertions.assertThrows(Exception.class, () -> expressionHandler.createEvaluationContextInternal(authentication, null));
		Assertions.assertEquals(NullPointerException.class, exception.getClass());
	}

	@Test
	void checkCreateEvaluationContextInternal() {
		StandardEvaluationContext standardEvaluationContext = expressionHandler.createEvaluationContextInternal(authentication, methodInvocation);
		Assertions.assertNotNull(standardEvaluationContext.getRootObject());
		Assertions.assertTrue(standardEvaluationContext.getRootObject().getValue() instanceof UAAMethodSecurityExpressionRoot);
		Assertions.assertTrue(standardEvaluationContext.getPropertyAccessors().size() > 0);
		Mockito.verify(methodInvocation, Mockito.times(3)).getMethod();
		Mockito.verify(methodInvocation, Mockito.times(1)).getArguments();
	}
}