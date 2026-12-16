// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.certificate.internal;

import java.security.cert.X509Certificate;
import java.util.Collections;

import org.springframework.security.authentication.AbstractAuthenticationToken;

public class CertificateAuthenticationToken extends AbstractAuthenticationToken {

	private X509Certificate certificate;

	public CertificateAuthenticationToken(X509Certificate certificate) {
		super(Collections.emptyList());
		this.certificate = certificate;
		setAuthenticated(false);
	}

	public X509Certificate getCertificate() {
		return certificate;
	}

	@Override public Object getCredentials() {
		return null;
	}

	@Override public Object getPrincipal() {
		return certificate;
	}

}
