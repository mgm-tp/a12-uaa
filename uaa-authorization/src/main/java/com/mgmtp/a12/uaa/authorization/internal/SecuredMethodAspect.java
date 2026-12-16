// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.internal;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PostFilter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.access.prepost.PreFilter;

//@Aspect
//@Component
//@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class SecuredMethodAspect {

	@Pointcut("execution(@org.springframework.security.access.prepost.PostAuthorize * *(..))")
	public void publicMethodWithPostSecurity() {
		// just pointcut definition
	}

	@Pointcut("execution(@org.springframework.security.access.prepost.PreAuthorize * *(..))")
	public void publicMethodWithPreSecurity() {
		// just pointcut definition
	}

	@Pointcut("execution(@org.springframework.security.access.prepost.PostFilter * *(..))")
	public void publicMethodWithPostFilter() {
		// just pointcut definition
	}

	@Pointcut("execution(@org.springframework.security.access.prepost.PreFilter * *(..))")
	public void publicMethodWithPreFilter() {
		// just pointcut definition
	}

	@Around(value = """
		publicMethodWithPostSecurity()\
		 && target(bean)\
		 && @annotation(postAuthorizeAnnotation)\
		""")
	public Object secureMethodPostAuthorize(ProceedingJoinPoint joinPoint, Object bean, PostAuthorize postAuthorizeAnnotation) throws Throwable {
		return executeMethod(joinPoint);
	}

	@Around(value = """
		publicMethodWithPreSecurity()\
		 && target(bean)\
		 && @annotation(preAuthorizeAnnotation)\
		""")
	public Object secureMethodPreAuthorize(ProceedingJoinPoint joinPoint, Object bean, PreAuthorize preAuthorizeAnnotation) throws Throwable {
		return executeMethod(joinPoint);
	}

	@Around(value = """
		publicMethodWithPostFilter()\
		 && target(bean)\
		 && @annotation(postFilterAnnotation)\
		""")
	public Object secureMethodPostFilter(ProceedingJoinPoint joinPoint, Object bean, PostFilter postFilterAnnotation) throws Throwable {
		return executeMethod(joinPoint);
	}

	@Around(value = """
		publicMethodWithPreFilter()\
		 && target(bean)\
		 && @annotation(preFilterAnnotation)\
		""")
	public Object secureMethodPreFilter(ProceedingJoinPoint joinPoint, Object bean, PreFilter preFilterAnnotation) throws Throwable {
		return executeMethod(joinPoint);
	}
	
	private void scanParameters(ProceedingJoinPoint joinPoint) {
		
	}

	private Object executeMethod(ProceedingJoinPoint joinPoint) throws Throwable {
		UAAUserDetails currentUser = UserUtils.resolveCurrentUser();
		//		currentUser.permissionInCheckStarted();
		Object methodResult = joinPoint.proceed();
		//		currentUser.permissionInCheckFinished();
		return methodResult;
	}

}
