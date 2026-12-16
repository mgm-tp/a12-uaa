// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config.selfconfiguration;

import org.springframework.http.HttpMethod;

public class SamlConfiguration extends LocalConfiguration {
	private SsoConfiguration ssoConfiguration;
	private HttpMethod logoutMethod;

	public SsoConfiguration getSsoConfiguration() {
		return ssoConfiguration;
	}

	public void setSsoConfiguration(SsoConfiguration ssoConfiguration) {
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
		return "SamlConfiguration [ssoConfiguration=" + ssoConfiguration + ", logoutMethod=" + logoutMethod + "]";
	}

}
