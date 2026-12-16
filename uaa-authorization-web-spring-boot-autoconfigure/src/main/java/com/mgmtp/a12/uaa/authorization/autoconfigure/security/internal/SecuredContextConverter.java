// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.autoconfigure.security.internal;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.boot.context.properties.ConfigurationPropertiesBinding;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
@ConfigurationPropertiesBinding
public class SecuredContextConverter implements Converter<String, SecuredContext> {

	private static final Pattern PATTERN = Pattern.compile("^(.*[^ ])::([^ ].*)$");

	@Override
	public SecuredContext convert(String source) {
		Matcher matcher = PATTERN.matcher(source);
		if (!matcher.matches()) {
			throw new IllegalArgumentException(
				"The values should follow this pattern: <uri>::<scope name>. For example: /actuator/::MyActuatorScope,/loadCompany/::MyLoadCompanyScope");
		}
		return new SecuredContext(matcher.group(1), matcher.group(2));
	}
}
