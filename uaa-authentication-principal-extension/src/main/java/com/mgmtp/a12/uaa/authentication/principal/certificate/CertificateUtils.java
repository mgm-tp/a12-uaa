// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.certificate;

import java.security.cert.X509Certificate;

import org.bouncycastle.asn1.ASN1Primitive;
import org.bouncycastle.cert.jcajce.JcaX509ExtensionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CertificateUtils {

	private static final Logger LOGGER = LoggerFactory.getLogger(CertificateUtils.class);

	public static String getAttributeValueFromCertificateExtension(X509Certificate certificate, String attributeName) {
		try {
			ASN1Primitive extensionValue = JcaX509ExtensionUtils.parseExtensionValue(certificate.getExtensionValue(attributeName));
			return extensionValue.toString();
		} catch (Exception e) {
			LOGGER.error("Has error when get attribute value from certificate extension", e);
		}
		return null;
	}

}
