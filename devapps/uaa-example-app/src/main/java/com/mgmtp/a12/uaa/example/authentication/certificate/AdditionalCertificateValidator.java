// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.authentication.certificate;

import java.security.cert.X509Certificate;

import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.certificate.CertificateValidator;

@Component
@ConditionalOnAuthentication(AuthenticationType.CERTIFICATE)
public class AdditionalCertificateValidator implements CertificateValidator {

	@Override
	public boolean validate(X509Certificate certificateToVerify) {
		return certificateToVerify.getIssuerX500Principal().getName() != null;
	}

}
