// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.config.client.properties;

import com.mgmtp.a12.uaa.authentication.config.common.EnabledProperty;
import com.mgmtp.a12.uaa.authentication.config.common.UrlProperty;

public class OidcProperties {
	private ConfidentialClientProperties confidentialClient = new ConfidentialClientProperties();
	private PublicClientProperties publicClient = new PublicClientProperties();

	private EnabledProperty idpLogout = new EnabledProperty(true);

	public EnabledProperty getIdpLogout() {
		return idpLogout;
	}

	public ConfidentialClientProperties getConfidentialClient() {
		return confidentialClient;
	}

	public void setConfidentialClient(ConfidentialClientProperties confidentialClient) {
		this.confidentialClient = confidentialClient;
	}

	public PublicClientProperties getPublicClient() {
		return publicClient;
	}

	public void setPublicClient(PublicClientProperties publicClient) {
		this.publicClient = publicClient;
	}

	@Override
	public String toString() {
		return "OidcProperties{" +
			"confidentialClient=" + confidentialClient +
			", publicClient=" + publicClient +
			", logoutIdp=" + idpLogout +
			'}';
	}

	public static class PublicClientProperties extends LoginLogoutAwareProperties {

		private String clientId;
		private String realmName;
		private UrlProperty idpBase = new UrlProperty("http://localhost:9090");
		private UrlProperty tokenExchangeRelative = new UrlProperty("token");
		private UrlProperty loginRedirectRelative = new UrlProperty("callback");
		private UrlProperty logoutRedirectRelative = new UrlProperty("logout");
		private UrlProperty silentRedirectRelative = new UrlProperty("silent_renew.html");
		private Boolean enableRefreshTokenGrant = false;
		private Integer tokenRenewThresholdInSeconds = 60;
		private String currentUserUrl;
		private SsoProperties ssoConfiguration = new SsoProperties();

		public PublicClientProperties() {
			setLoginRelative(new UrlProperty("auth"));
			setLogoutRelative(new UrlProperty("logout"));
		}

		public String getClientId() {
			return clientId;
		}

		public void setClientId(String clientId) {
			this.clientId = clientId;
		}

		public String getRealmName() {
			return realmName;
		}

		public void setRealmName(String realmName) {
			this.realmName = realmName;
		}

		public UrlProperty getIdpBase() {
			return idpBase;
		}

		public void setIdpBase(UrlProperty idpBase) {
			this.idpBase = idpBase;
		}

		public UrlProperty getTokenExchangeRelative() {
			return tokenExchangeRelative;
		}

		public void setTokenExchangeRelative(UrlProperty tokenExchangeRelative) {
			this.tokenExchangeRelative = tokenExchangeRelative;
		}

		public UrlProperty getLoginRedirectRelative() {
			return loginRedirectRelative;
		}

		public void setLoginRedirectRelative(UrlProperty loginRedirectRelative) {
			this.loginRedirectRelative = loginRedirectRelative;
		}

		public UrlProperty getLogoutRedirectRelative() {
			return logoutRedirectRelative;
		}

		public void setLogoutRedirectRelative(UrlProperty logoutRedirectRelative) {
			this.logoutRedirectRelative = logoutRedirectRelative;
		}

		public UrlProperty getSilentRedirectRelative() {
			return silentRedirectRelative;
		}

		public void setSilentRedirectRelative(UrlProperty silentRedirectRelative) {
			this.silentRedirectRelative = silentRedirectRelative;
		}

		public Boolean getEnableRefreshTokenGrant() {
			return enableRefreshTokenGrant;
		}

		public void setEnableRefreshTokenGrant(Boolean enableRefreshTokenGrant) {
			this.enableRefreshTokenGrant = enableRefreshTokenGrant;
		}

		public Integer getTokenRenewThresholdInSeconds() {
			return tokenRenewThresholdInSeconds;
		}

		public void setTokenRenewThresholdInSeconds(Integer tokenRenewThresholdInSeconds) {
			this.tokenRenewThresholdInSeconds = tokenRenewThresholdInSeconds;
		}

		public String getCurrentUserUrl() {
			return currentUserUrl;
		}

		public void setCurrentUserUrl(String currentUserUrl) {
			this.currentUserUrl = currentUserUrl;
		}

		public SsoProperties getSsoConfiguration() {
			return ssoConfiguration;
		}

		public void setSsoConfiguration(SsoProperties ssoConfiguration) {
			this.ssoConfiguration = ssoConfiguration;
		}

		@Override
		public String toString() {
			return super.toString() + "PublicClientProperties{" +
				"clientId='" + clientId + '\'' +
				", realmName='" + realmName + '\'' +
				", idpBase=" + idpBase +
				", tokenExchangeRelative=" + tokenExchangeRelative +
				", loginRedirectRelative=" + loginRedirectRelative +
				", logoutRedirectRelative=" + logoutRedirectRelative +
				", silentRedirectRelative=" + silentRedirectRelative +
				", enableRefreshTokenGrant=" + enableRefreshTokenGrant +
				", tokenRenewThresholdInSeconds=" + tokenRenewThresholdInSeconds +
				", ssoConfiguration=" + ssoConfiguration +
				'}';
		}
	}

	public static class ConfidentialClientProperties extends LoginLogoutAwareProperties {

		private String clientId;
		private String realmName;
		private Integer tokenRenewThresholdInSeconds = 60;
		private UrlProperty idpBase = new UrlProperty("http://localhost:9090");

		public ConfidentialClientProperties() {
			setLoginRelative(new UrlProperty("token"));
			setLogoutRelative(new UrlProperty("logout"));
		}

		public String getClientId() {
			return clientId;
		}

		public void setClientId(String clientId) {
			this.clientId = clientId;
		}

		public String getRealmName() {
			return realmName;
		}

		public void setRealmName(String realmName) {
			this.realmName = realmName;
		}

		public Integer getTokenRenewThresholdInSeconds() {
			return tokenRenewThresholdInSeconds;
		}

		public void setTokenRenewThresholdInSeconds(Integer tokenRenewThresholdInSeconds) {
			this.tokenRenewThresholdInSeconds = tokenRenewThresholdInSeconds;
		}

		public UrlProperty getIdpBase() {
			return idpBase;
		}

		public void setIdpBase(UrlProperty idpBase) {
			this.idpBase = idpBase;
		}

		@Override
		public String toString() {
			return super.toString() + "ConfidentialClientProperties{" +
				"clientId='" + clientId + '\'' +
				", realmName='" + realmName + '\'' +
				", tokenRenewThresholdInSeconds='" + tokenRenewThresholdInSeconds + '\'' +
				", idpBase=" + idpBase +
				'}';
		}
	}
}
