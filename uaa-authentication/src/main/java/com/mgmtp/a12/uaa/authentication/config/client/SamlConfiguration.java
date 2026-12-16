// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.config.client;

public class SamlConfiguration extends BaseAuthenticationConfiguration {
	private SsoConfiguration ssoConfiguration;

	public SsoConfiguration getSsoConfiguration() {
		return ssoConfiguration;
	}

	public void setSsoConfiguration(SsoConfiguration ssoConfiguration) {
		this.ssoConfiguration = ssoConfiguration;
	}

	@Override
	public String toString() {
		return super.toString() + "SamlConfiguration{" +
			", ssoConfiguration=" + ssoConfiguration +
			'}';
	}
}
