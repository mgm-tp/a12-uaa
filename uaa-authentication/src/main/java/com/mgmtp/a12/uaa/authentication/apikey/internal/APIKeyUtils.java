// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.apikey.internal;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;

import org.bouncycastle.util.encoders.Base64;
import org.springframework.core.io.Resource;

class APIKeyUtils {

	private APIKeyUtils() {
	}

	/**
	 * convert certificate string to X509Certificate object
	 * @param certEntry as base64 encode string
	 * @return X509Certificate object
	 */
	public static X509Certificate getX509Certificate(String certEntry) {
		byte[] certEntryBytes = Base64.decode(certEntry);
		try (InputStream inputStream = new ByteArrayInputStream(certEntryBytes)) {
			CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
			return (X509Certificate) certFactory.generateCertificate(inputStream);
		} catch (Exception e) {
			throw new IllegalArgumentException("Can not get the certificate", e);
		}
	}

	/**
	 * convert certificate string to X509Certificate object
	 * @param certEntry as pem encoded certificate string
	 * @return X509Certificate object
	 */
	public static X509Certificate getX509Certificate(Resource certEntry) {
		try (InputStream inputStream = certEntry.getInputStream()) {
			CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
			return (X509Certificate) certFactory.generateCertificate(inputStream);
		} catch (Exception e) {
			throw new IllegalArgumentException("Can not get the certificate", e);
		}
	}

}
