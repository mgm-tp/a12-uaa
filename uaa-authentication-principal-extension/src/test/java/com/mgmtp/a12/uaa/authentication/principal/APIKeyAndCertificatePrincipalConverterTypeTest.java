// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import com.mgmtp.a12.uaa.authentication.apikey.APIKeyConverter;
import com.mgmtp.a12.uaa.authentication.certificate.CertificateConverter;
import com.mgmtp.a12.uaa.authentication.principal.apikey.internal.APIKeyPrincipalConverter;
import com.mgmtp.a12.uaa.authentication.principal.certificate.internal.CertificatePrincipalConverter;

class APIKeyAndCertificatePrincipalConverterTypeTest {

	@Test
	void api_key_principal_converter_should_not_implement_certificate_converter() {
		Assertions.assertTrue(APIKeyConverter.class.isAssignableFrom(APIKeyPrincipalConverter.class));
		Assertions.assertFalse(CertificateConverter.class.isAssignableFrom(APIKeyPrincipalConverter.class));
	}

	@Test
	void certificate_principal_converter_should_not_implement_api_key_converter() {
		Assertions.assertTrue(CertificateConverter.class.isAssignableFrom(CertificatePrincipalConverter.class));
		Assertions.assertFalse(APIKeyConverter.class.isAssignableFrom(CertificatePrincipalConverter.class));
	}
}
