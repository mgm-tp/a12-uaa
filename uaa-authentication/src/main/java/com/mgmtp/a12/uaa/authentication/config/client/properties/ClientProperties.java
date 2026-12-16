// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.config.client.properties;

import java.util.ArrayList;
import java.util.List;

import com.mgmtp.a12.uaa.authentication.config.client.TokenConfiguration;

public class ClientProperties extends BaseProperties {

	private SamlProperties saml = new SamlProperties();
	private OidcProperties oidc = new OidcProperties();
	private List<TokenConfiguration> tokenConfigurations = new ArrayList<>();
	private CacheProperties cache;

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

	public List<TokenConfiguration> getTokenConfigurations() {
		return tokenConfigurations;
	}

	public void setTokenConfigurations(List<TokenConfiguration> tokenConfigurations) {
		this.tokenConfigurations = tokenConfigurations;
	}

	public CacheProperties getCache() {
		return cache;
	}

	public void setCache(CacheProperties cache) {
		this.cache = cache;
	}

	@Override public String toString() {
		return "ClientProperties{" +
			"saml=" + saml +
			", oidc=" + oidc +
			", tokenConfigurations=" + tokenConfigurations +
			", cache=" + cache +
			'}';
	}
}
