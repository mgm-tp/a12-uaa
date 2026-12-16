// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.internal.data;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Store the response data from Token Renewal's REST API (/token).
 */
public class TokenData {

	@JsonProperty("access_token")
	private String accessToken;
	@JsonProperty("token_renew_in_seconds")
	private String tokenRenewInSeconds;

	public TokenData() {
	}

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	public String getTokenRenewInSeconds() {
		return tokenRenewInSeconds;
	}

	public void setTokenRenewInSeconds(String tokenRenewInSeconds) {
		this.tokenRenewInSeconds = tokenRenewInSeconds;
	}
}
