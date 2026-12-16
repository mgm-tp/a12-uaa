// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.internal;

import java.security.cert.X509Certificate;

/**
 * Formats X509 certificate fields for the server side log. Certificates are identified by subject, issuer
 * and serial number, never by their content, and every accessor tolerates a missing certificate so that a
 * log statement can never turn a rejected authentication into a failure of its own.
 */
public class X509CertificateUtils {

	private X509CertificateUtils() {
	}

	public static String subjectOf(X509Certificate certificate) {
		return certificate == null ? null : String.valueOf(certificate.getSubjectX500Principal());
	}

	public static String issuerOf(X509Certificate certificate) {
		return certificate == null ? null : String.valueOf(certificate.getIssuerX500Principal());
	}

	public static String serialNumberOf(X509Certificate certificate) {
		return certificate == null ? null : String.valueOf(certificate.getSerialNumber());
	}

	public static String notBeforeOf(X509Certificate certificate) {
		return certificate == null ? null : String.valueOf(certificate.getNotBefore());
	}

	public static String notAfterOf(X509Certificate certificate) {
		return certificate == null ? null : String.valueOf(certificate.getNotAfter());
	}

}
