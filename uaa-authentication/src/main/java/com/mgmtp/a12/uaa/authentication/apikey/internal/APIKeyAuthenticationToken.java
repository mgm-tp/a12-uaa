// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.apikey.internal;

import java.util.Collections;

import org.springframework.security.authentication.AbstractAuthenticationToken;

public class APIKeyAuthenticationToken extends AbstractAuthenticationToken {

	private String apiKey;

	public APIKeyAuthenticationToken(String apiKey) {
		super(Collections.emptyList());
		this.apiKey = apiKey;
		setAuthenticated(false);
	}

	public String getApiKey() {
		return apiKey;
	}

	@Override
	public Object getCredentials() {
		return null;
	}

	@Override
	public Object getPrincipal() {
		return apiKey;

	}

}
