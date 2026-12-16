// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.internal;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Set;
import java.util.stream.Collectors;

import org.reflections.Reflections;
import org.reflections.scanners.Scanners;

public class AuthorizationConfigurationScanner {

	private final Reflections methodReflections;

	private final Reflections typeReflections;

	public AuthorizationConfigurationScanner(String ...packagesToScan) {
		this.methodReflections = new Reflections(packagesToScan, Scanners.MethodsAnnotated);
		this.typeReflections = new Reflections(packagesToScan, Scanners.TypesAnnotated, Scanners.SubTypes);
	}

	public Set<Method> scanAnnotatedMethods(Class<? extends Annotation> annotationType) {
		return methodReflections.getMethodsAnnotatedWith(annotationType);
	}

	public Set<Class<?>> scanAnnotatedTypes(Class<? extends Annotation> annotationType) {
		return typeReflections.getTypesAnnotatedWith(annotationType);
	}

	public <T extends Annotation> Set<String> getAnnotationExpressionsOfMethods(Set<Method> methods, Class<T> annotationType,
		AnnotationExpressionGetter expressionGetter) {
		return methods.stream().map(method -> {
			T annotation = method.getAnnotation(annotationType);
			return annotation != null ? expressionGetter.get(annotation) : "";
		}).collect(Collectors.toSet());
	}

	public <T extends Annotation> Set<String> getAnnotationExpressionsOfTypes(Set<Class<?>> types, Class<T> annotationType,
		AnnotationExpressionGetter expressionGetter) {
		return types.stream().map(type -> {
			T annotation = type.getAnnotation(annotationType);
			return annotation != null ? expressionGetter.get(annotation) : "";
		}).collect(Collectors.toSet());
	}

	@FunctionalInterface
	public interface AnnotationExpressionGetter<A extends Annotation> {
		String get(A annotation);
	}
}
