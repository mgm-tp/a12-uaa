/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED “AS IS” AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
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
