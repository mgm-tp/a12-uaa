// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.autoconfigure;

import jakarta.validation.Valid;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.validation.annotation.Validated;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;

@ConfigurationProperties("mgmtp.a12.uaa")
@Validated
public class AuthenticationAutoconfigProperties {

	@NestedConfigurationProperty
	@Valid
	private AuthenticationProperties authentication = new AuthenticationProperties();

	public AuthenticationProperties getAuthentication() {
		return authentication;
	}

	public void setAuthentication(AuthenticationProperties authentication) {
		this.authentication = authentication;
	}
}
