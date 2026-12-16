// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.saml.internal;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.opensaml.saml.saml2.core.Assertion;
import org.opensaml.saml.saml2.core.Response;
import org.springframework.util.CollectionUtils;

import com.mgmtp.a12.uaa.authentication.saml.SamlAssertionUtils;

public class AssertionUtils {

	public static Optional<String> findAttribute(Response response, String propertyName) {
		Assertion assertion = CollectionUtils.firstElement(response.getAssertions());
		Map<String, List<Object>> attributes = SamlAssertionUtils.getAssertionAttributes(assertion);

		Optional<String> propertyValue = attributes.entrySet().stream()
			.filter(entry -> entry.getKey().equals(propertyName))
			.map(entry -> CollectionUtils.firstElement(entry.getValue()))
			.map(value -> String.valueOf(value))
			.findFirst();

		return propertyValue;

	}

}
