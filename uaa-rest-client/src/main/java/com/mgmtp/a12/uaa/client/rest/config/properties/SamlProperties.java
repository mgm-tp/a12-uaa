// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config.properties;

import com.mgmtp.a12.uaa.client.rest.config.common.UrlProperty;

public class SamlProperties extends LocalProperties {
	private SsoProperties ssoConfiguration = new SsoProperties();

	public SamlProperties() {
		setLogoutRelative(new UrlProperty("user/logout"));
	}

	public SsoProperties getSsoConfiguration() {
		return ssoConfiguration;
	}

	public void setSsoConfiguration(SsoProperties ssoConfiguration) {
		this.ssoConfiguration = ssoConfiguration;
	}

	@Override
	public String toString() {
		return "SamlProperties{" +
			"ssoConfiguration=" + ssoConfiguration +
			'}';
	}
}
