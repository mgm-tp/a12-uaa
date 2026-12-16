// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.backend.autoconfigure;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import com.mgmtp.a12.uaa.authorization.config.common.EnabledProperty;

@ConfigurationProperties("mgmtp.a12.uaa.authentication.backend")
@Validated
public class BackendAuthenticationAutoconfigProperties {

	boolean enabled = false;
	private EnabledProperty grantSuperUserPrivileges = new EnabledProperty(false);

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public EnabledProperty getGrantSuperUserPrivileges() {
		return grantSuperUserPrivileges;
	}

	public void setGrantSuperUserPrivileges(EnabledProperty grantSuperUserPrivileges) {
		this.grantSuperUserPrivileges = grantSuperUserPrivileges;
	}

}
