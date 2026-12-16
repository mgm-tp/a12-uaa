// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;

/**
 * Store all authorization related data and optional expiration time.
 */
public class AuthorizationData {

	@JsonProperty
	private String authenticationToken;
	private Integer tokenRenewInSeconds;
	@JsonProperty
	private TokenType authenticationTokenType;
	@JsonProperty
	private String sessionId;
	@JsonProperty
	private String refreshToken;
	@JsonProperty
	private String oauth2IdToken;
	@JsonProperty
	private String uniqueUserIdentification;

	public AuthorizationData() {
	}

	public AuthorizationData(String authenticationToken, TokenType authenticationTokenType, String sessionId, Integer tokenRenewInSeconds) {
		this(authenticationToken, authenticationTokenType, sessionId, UUID.randomUUID().toString(), tokenRenewInSeconds);
	}

	public AuthorizationData(String authenticationToken, TokenType authenticationTokenType, String sessionId, String uniqueUserIdentification,
		Integer tokenRenewInSeconds) {
		this.authenticationToken = authenticationToken;
		this.tokenRenewInSeconds = tokenRenewInSeconds;
		this.authenticationTokenType = authenticationTokenType;
		this.sessionId = sessionId;
		this.uniqueUserIdentification = uniqueUserIdentification;
	}

	public String getAuthenticationToken() {
		return authenticationToken;
	}

	public Integer getTokenRenewInSeconds() {
		return tokenRenewInSeconds;
	}

	public TokenType getAuthenticationTokenType() {
		return authenticationTokenType;
	}

	public String getSessionId() {
		return sessionId;
	}

	public String getRefreshToken() {
		return refreshToken;
	}

	public void setRefreshToken(String refreshToken) {
		this.refreshToken = refreshToken;
	}

	public String getOauth2IdToken() {
		return oauth2IdToken;
	}

	public void setOauth2IdToken(String oauth2IdToken) {
		this.oauth2IdToken = oauth2IdToken;
	}

	public String getUniqueUserIdentification() {
		return uniqueUserIdentification;
	}

	public void setUniqueUserIdentification(String uniqueUserIdentification) {
		this.uniqueUserIdentification = uniqueUserIdentification;
	}

	@JsonIgnore
	public boolean isValid() {
		return authenticationTokenType != null && authenticationToken != null;
	}

	public void validate() {
		if (!isValid()) {
			List<String> missing = new ArrayList<>(2);
			if (authenticationToken == null) {
				missing.add("authenticationToken");
			}
			if (authenticationTokenType == null) {
				missing.add("authenticationTokenType");
			}
			throw new IllegalStateException("Missing required cookies/header %s in the authorization data".formatted(missing));
		}
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((authenticationToken == null) ? 0 : authenticationToken.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		AuthorizationData other = (AuthorizationData) obj;
		if (authenticationToken == null) {
			if (other.authenticationToken != null)
				return false;
		} else if (!authenticationToken.equals(other.authenticationToken))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "AuthorizationData [authenticationToken=" + "*****" + ", authenticationTokenType=" + authenticationTokenType + "," +
			"sessionId=" + sessionId + ", refreshToken=" + "*****" + "]";
	}

}
