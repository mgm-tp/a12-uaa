// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.internal.validation;

import java.util.Base64;

import jakarta.validation.ConstraintValidatorContext;

import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraintvalidation.HibernateConstraintValidatorContext;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;

public class ProperSecretValueValidator extends AbstractTypeStringValidator<ProperSecretValue, String> {

	public ProperSecretValueValidator() {
		super(AuthenticationType.ACTIVE_DIRECTORY_LDAP, AuthenticationType.LOCAL, AuthenticationType.SAML, AuthenticationType.UAA_ACCESS_TOKEN);
	}

	@Override
	boolean validateValue(String secret, ConstraintValidatorContext context) {
		secret = StringUtils.defaultString(secret);
		byte[] decodedSecret = Base64.getDecoder().decode(secret);
		HibernateConstraintValidatorContext validatorContext = context.unwrap(HibernateConstraintValidatorContext.class);
		validatorContext.addMessageParameter("decodedSecret", new String(decodedSecret));
		return decodedSecret.length == 32;
	}

}
