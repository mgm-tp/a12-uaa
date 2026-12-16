// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.config.client.properties;

import org.springframework.http.HttpMethod;

import com.mgmtp.a12.uaa.authentication.config.common.UrlProperty;

public class SamlProperties extends LoginLogoutAwareProperties {

	private SsoProperties ssoConfiguration = new SsoProperties();
	private HttpMethod logoutMethod = HttpMethod.POST;

	public SamlProperties() {
		setLogoutRelative(new UrlProperty("user/logout"));
	}

	public SsoProperties getSsoConfiguration() {
		return ssoConfiguration;
	}

	public void setSsoConfiguration(SsoProperties ssoConfiguration) {
		this.ssoConfiguration = ssoConfiguration;
	}

	public HttpMethod getLogoutMethod() {
		return logoutMethod;
	}

	public void setLogoutMethod(HttpMethod logoutMethod) {
		this.logoutMethod = logoutMethod;
	}

	@Override
	public String toString() {
		return "SamlProperties [ssoConfiguration=" + ssoConfiguration + ", logoutMethod=" +
			logoutMethod + ", logoutRelative=" + getLogoutRelative().getUrl() + "]";
	}

}
