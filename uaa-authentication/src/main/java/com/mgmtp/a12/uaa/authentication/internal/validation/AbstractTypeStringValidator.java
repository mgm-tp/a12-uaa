// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.internal.validation;

import java.lang.annotation.Annotation;
import java.util.List;
import java.util.Optional;

import jakarta.inject.Inject;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.core.env.Environment;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;

public abstract class AbstractTypeStringValidator<T extends Annotation, V> implements ConstraintValidator<T, V> {

	private static final String UAA_AUTHENTICATION_TYPES = "mgmtp.a12.uaa.authentication.types";

	private AuthenticationType[] types;

	@Inject
	private Environment env;

	public AbstractTypeStringValidator(AuthenticationType... type) {
		this.types = type;
	}

	AuthenticationType[] getTypes() {
		return types;
	}

	void setTypes(AuthenticationType... types) {
		this.types = types;
	}

	@Override
	public boolean isValid(V value, ConstraintValidatorContext context) {
		String configuredTypeValues = Optional.ofNullable(env.getProperty(UAA_AUTHENTICATION_TYPES)).orElse(AuthenticationType.LOCAL.name());
		List<AuthenticationType> configuredTypes = AuthenticationType.fromTypesList(configuredTypeValues);

		if (CollectionUtils.containsAny(configuredTypes, types)) {
			return validateValue(value, context);
		}
		return true;
	}

	abstract boolean validateValue(V value, ConstraintValidatorContext context);

}
