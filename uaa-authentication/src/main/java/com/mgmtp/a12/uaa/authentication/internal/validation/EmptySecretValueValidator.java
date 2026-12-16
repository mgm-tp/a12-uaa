// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.internal.validation;

import jakarta.validation.ConstraintValidatorContext;

import org.apache.commons.lang3.StringUtils;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;

public class EmptySecretValueValidator extends AbstractTypeStringValidator<EmptySecretValue, String> {

	EmptySecretValueValidator() {
		super(AuthenticationType.ACTIVE_DIRECTORY_LDAP, AuthenticationType.LOCAL, AuthenticationType.SAML);
	}

	@Override
	boolean validateValue(String secret, ConstraintValidatorContext context) {
		return StringUtils.isNotEmpty(secret);
	}

}
