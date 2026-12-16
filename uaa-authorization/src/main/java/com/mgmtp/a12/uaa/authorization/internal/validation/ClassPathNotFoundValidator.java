// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.internal.validation;

import jakarta.inject.Inject;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;

public class ClassPathNotFoundValidator implements ConstraintValidator<ClassPathNotFound, String> {

	@Inject
	private ResourceLoader resourceLoader;

	@Override public boolean isValid(String value, ConstraintValidatorContext context) {
		Resource definitionResource = resourceLoader.getResource(value);
		return definitionResource.exists();
	}
}
