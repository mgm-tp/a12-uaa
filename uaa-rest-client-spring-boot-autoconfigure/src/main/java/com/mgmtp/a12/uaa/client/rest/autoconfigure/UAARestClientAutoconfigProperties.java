// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.autoconfigure;

import jakarta.validation.Valid;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.validation.annotation.Validated;

import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;

@ConfigurationProperties("mgmtp.a12.uaa.authentication.client")
@Validated
public class UAARestClientAutoconfigProperties {

	@NestedConfigurationProperty
	@Valid
	private UAARestClientProperties rest = new UAARestClientProperties();

	public UAARestClientProperties getRest() {
		return rest;
	}

	public void setRest(UAARestClientProperties rest) {
		this.rest = rest;
	}

}
