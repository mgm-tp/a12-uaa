// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.authentication.saml;

import java.util.Arrays;
import java.util.List;

import org.opensaml.saml.saml2.core.AuthnContextComparisonTypeEnumeration;

import com.mgmtp.a12.uaa.authentication.saml.RequestContextDataGenerator;

/**
 * BundID request context data generator.
 *
 */
//@Component
//@ConditionalOnAuthentication(AuthenticationType.SAML)
//Enable it only when there are meaningful data
public class BundIdRequestContextDataGenerator implements RequestContextDataGenerator {

	@Override
	public List<String> generateClassReferenceData() {
		return Arrays.asList("STORK-QAA-Level-1", "STORK-QAA-Level-2");
	}

	@Override
	public List<String> generateDeclarationReferenceData() {
		return Arrays.asList("Ref-1", "Ref-2");
	}

	@Override
	public AuthnContextComparisonTypeEnumeration comparisonLevel() {
		return AuthnContextComparisonTypeEnumeration.MINIMUM;
	}

}
