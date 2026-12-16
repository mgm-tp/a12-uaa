// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.backend.internal;

import jakarta.inject.Inject;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.backend.Authenticated;
import com.mgmtp.a12.uaa.authentication.backend.BackendAuthenticationService;

@Component
@Aspect
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class AuthenticatedAspect {

	@Inject
	private BackendAuthenticationService backendAuthenticationService;

	@Pointcut("execution(@com.mgmtp.a12.uaa.authentication.backend.Authenticated * *(..))")
	public void publicMethodWithAuthentication() {
		// just pointcut definition
	}

	@Around(value = """
		publicMethodWithAuthentication()\
		 && target(bean)\
		 && @annotation(authorizationAnnotation)\
		""")
	public Object secureMethodPreFilter(ProceedingJoinPoint joinPoint, @SuppressWarnings("unused") Object bean, Authenticated authorizationAnnotation)
		throws Throwable {
		return executeMethod(joinPoint, authorizationAnnotation);
	}

	private Object executeMethod(ProceedingJoinPoint joinPoint, Authenticated authorizationAnnotation) throws Throwable {

		return backendAuthenticationService.executeWithBackendAuthentication(authorizationAnnotation.username(),
			LambdaUtils.uncheckedSupplier(() -> joinPoint.proceed()));

	}

}
