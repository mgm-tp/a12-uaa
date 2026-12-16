// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config.properties;

import com.mgmtp.a12.uaa.client.rest.config.AuthenticationType;
import com.mgmtp.a12.uaa.client.rest.config.validation.NotNullForAuthenticationType;

public class CertificateProperties {
	@NotNullForAuthenticationType(authenticationTypes = {
		AuthenticationType.CERTIFICATE }, message = "Certificate authentication requires 'keyStore' to be configured")
	private String keyStore;
	@NotNullForAuthenticationType(authenticationTypes = {
		AuthenticationType.CERTIFICATE }, message = "Certificate authentication requires 'keyStorePassword' to be configured")
	private String keyStorePassword;
	@NotNullForAuthenticationType(authenticationTypes = {
		AuthenticationType.CERTIFICATE }, message = "Certificate authentication requires 'trustStore' to be configured")
	private String trustStore;
	@NotNullForAuthenticationType(authenticationTypes = {
		AuthenticationType.CERTIFICATE }, message = "Certificate authentication requires 'trustStorePassword' to be configured")
	private String trustStorePassword;

	public String getKeyStore() {
		return keyStore;
	}

	public void setKeyStore(String keyStore) {
		this.keyStore = keyStore;
	}

	public String getKeyStorePassword() {
		return keyStorePassword;
	}

	public void setKeyStorePassword(String keyStorePassword) {
		this.keyStorePassword = keyStorePassword;
	}

	public String getTrustStore() {
		return trustStore;
	}

	public void setTrustStore(String trustStore) {
		this.trustStore = trustStore;
	}

	public String getTrustStorePassword() {
		return trustStorePassword;
	}

	public void setTrustStorePassword(String trustStorePassword) {
		this.trustStorePassword = trustStorePassword;
	}

	@Override public String toString() {
		return "CertificateProperties{" +
			"keyStore='" + keyStore + '\'' +
			", keyStorePassword='" + keyStorePassword + '\'' +
			", trustStore='" + trustStore + '\'' +
			", trustStorePassword='" + trustStorePassword + '\'' +
			'}';
	}
}
