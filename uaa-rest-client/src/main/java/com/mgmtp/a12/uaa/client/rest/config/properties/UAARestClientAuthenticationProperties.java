// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config.properties;

import jakarta.validation.Valid;

import com.mgmtp.a12.uaa.client.rest.config.AuthenticationType;
import com.mgmtp.a12.uaa.client.rest.config.common.UrlProperty;
import com.mgmtp.a12.uaa.client.rest.config.validation.NotNullForAuthenticationType;

public class UAARestClientAuthenticationProperties {

	@NotNullForAuthenticationType(authenticationTypes = { AuthenticationType.LOCAL,
		AuthenticationType.ACTIVE_DIRECTORY_LDAP }, message = "Missing configuration for relative login url")
	private UrlProperty loginRelative = new UrlProperty("user/local/login");
	@NotNullForAuthenticationType(authenticationTypes = { AuthenticationType.SAML, AuthenticationType.LOCAL, AuthenticationType.ACTIVE_DIRECTORY_LDAP,
		AuthenticationType.OAUTH2 }, message = "Missing configuration for username")
	private String username = "admin";
	@NotNullForAuthenticationType(authenticationTypes = { AuthenticationType.SAML, AuthenticationType.LOCAL, AuthenticationType.ACTIVE_DIRECTORY_LDAP,
		AuthenticationType.OAUTH2 }, message = "Missing configuration for password")
	private String password = "admin";
	@NotNullForAuthenticationType(authenticationTypes = { AuthenticationType.SAML }, message = "Missing configuration for Saml")
	private SamlProperties saml;
	@NotNullForAuthenticationType(authenticationTypes = { AuthenticationType.OAUTH2 }, message = "Missing configuration for Oauth2")
	private OidcProperties oidc = new OidcProperties();
	@Valid
	@NotNullForAuthenticationType(authenticationTypes = { AuthenticationType.CERTIFICATE }, message = "Missing configuration for properties of Certificate")
	private CertificateProperties certificate = new CertificateProperties();

	public UrlProperty getLoginRelative() {
		return loginRelative;
	}

	public void setLoginRelative(UrlProperty loginRelative) {
		this.loginRelative = loginRelative;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public SamlProperties getSaml() {
		return saml;
	}

	public void setSaml(SamlProperties saml) {
		this.saml = saml;
	}

	public OidcProperties getOidc() {
		return oidc;
	}

	public void setOidc(OidcProperties oidc) {
		this.oidc = oidc;
	}

	public CertificateProperties getCertificate() {
		return certificate;
	}

	public void setCertificate(CertificateProperties certificate) {
		this.certificate = certificate;
	}

	@Override
	public String toString() {
		return "UAARestClientAuthenticationProperties{" +
			"loginRelative=" + loginRelative +
			", username='*****'" +
			", password='*****'" +
			", saml=" + saml +
			", oidc=" + oidc +
			", certificate=" + certificate +
			'}';
	}
}
