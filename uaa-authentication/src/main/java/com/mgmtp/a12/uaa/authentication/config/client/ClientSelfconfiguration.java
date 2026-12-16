// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.config.client;

import java.util.Arrays;
import java.util.List;

/**
 * Note this class must be aligned with ClientSelfconfiguration form REST client.
 *
 */
public class ClientSelfconfiguration {
	private String applicationBaseUrl;
	private String uaaBaseUrl;
	private String authorizationDataStore;
	private String[] excludedDelegatedContexts;
	private BaseAuthenticationConfiguration local;
	private BaseAuthenticationConfiguration activeDirectoryLdap;
	private SamlConfiguration saml;
	private OidcConfiguration oidc;
	private List<TokenConfiguration> tokens;
	private CacheConfiguration cache;

	public String getUaaBaseUrl() {
		return uaaBaseUrl;
	}

	public void setUaaBaseUrl(String uaaBaseUrl) {
		this.uaaBaseUrl = uaaBaseUrl;
	}

	public String getApplicationBaseUrl() {
		return applicationBaseUrl;
	}

	public void setApplicationBaseUrl(String uaaBaseUrl) {
		this.applicationBaseUrl = uaaBaseUrl;
	}

	public String getAuthorizationDataStore() {
		return authorizationDataStore;
	}

	public void setAuthorizationDataStore(String authorizationDataStore) {
		this.authorizationDataStore = authorizationDataStore;
	}

	public String[] getExcludedDelegatedContexts() {
		return excludedDelegatedContexts;
	}

	public void setExcludedDelegatedContexts(String[] excludedDelegatedContexts) {
		this.excludedDelegatedContexts = excludedDelegatedContexts;
	}

	public BaseAuthenticationConfiguration getLocal() {
		return local;
	}

	public void setLocal(BaseAuthenticationConfiguration local) {
		this.local = local;
	}

	public BaseAuthenticationConfiguration getActiveDirectoryLdap() {
		return activeDirectoryLdap;
	}

	public void setActiveDirectoryLdap(BaseAuthenticationConfiguration activeDirectoryLdap) {
		this.activeDirectoryLdap = activeDirectoryLdap;
	}

	public SamlConfiguration getSaml() {
		return saml;
	}

	public void setSaml(SamlConfiguration saml) {
		this.saml = saml;
	}

	public OidcConfiguration getOidc() {
		return oidc;
	}

	public void setOidc(OidcConfiguration oidc) {
		this.oidc = oidc;
	}

	public List<TokenConfiguration> getTokens() {
		return tokens;
	}

	public void setTokens(List<TokenConfiguration> tokens) {
		this.tokens = tokens;
	}

	public CacheConfiguration getCache() {
		return cache;
	}

	public void setCache(CacheConfiguration cache) {
		this.cache = cache;
	}

	@Override
	public String toString() {
		return "ClientSelfconfiguration [applicationBaseUrl=" + applicationBaseUrl + ", uaaBaseUrl=" + uaaBaseUrl + ", authorizationDataStore="
			+ authorizationDataStore + ", excludedDelegatedContexts=" + Arrays.toString(excludedDelegatedContexts) + ", local=" + local
			+ ", activeDirectoryLdap=" + activeDirectoryLdap + ", saml=" + saml + ", oidc=" + oidc + ", tokens=" + tokens + ", cache=" + cache + "]";
	}

}
