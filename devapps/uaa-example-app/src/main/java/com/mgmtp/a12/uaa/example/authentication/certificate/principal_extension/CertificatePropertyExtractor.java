// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.authentication.certificate.principal_extension;

import java.security.cert.X509Certificate;

import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PropertyExtractor;
import com.mgmtp.a12.uaa.authentication.principal.certificate.CertificateUtils;

@Component
@Profile("principal")
@ConditionalOnAuthentication(AuthenticationType.CERTIFICATE)
public class CertificatePropertyExtractor implements PropertyExtractor<X509Certificate> {

	private static final String COUNTRY = "1.2.276.256";

	@Override
	public String extractProperty(AbstractExtendedPrincipal<?> user, X509Certificate payload, String propertyName) {
		if (StringUtils.equals(propertyName, "nationality")) {
			return CertificateUtils.getAttributeValueFromCertificateExtension(payload, COUNTRY);
		}
		return null;
	}
}
