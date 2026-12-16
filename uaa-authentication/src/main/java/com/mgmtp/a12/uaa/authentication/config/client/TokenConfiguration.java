// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.config.client;

import org.springframework.http.HttpHeaders;

import com.mgmtp.a12.uaa.authentication.internal.TokenType;
import com.mgmtp.a12.uaa.authentication.security.login.internal.UAAAuthenticationSuccessHandler;

public class TokenConfiguration {
	private String authorizationHeaderName;
	private TokenType tokenType;
	private String generatedTokenHeaderName;
	private Boolean allowCredentials = false;

	public TokenConfiguration() {
	}

	private TokenConfiguration(final Builder builder) {
		this.authorizationHeaderName = builder.authorizationHeaderName;
		this.tokenType = builder.tokenType;
		this.generatedTokenHeaderName = builder.generatedTokenHeaderName;
		this.allowCredentials = builder.allowCredentials;
	}

	public String getAuthorizationHeaderName() {
		return authorizationHeaderName;
	}

	public void setAuthorizationHeaderName(String authorizationHeaderName) {
		this.authorizationHeaderName = authorizationHeaderName;
	}

	public TokenType getTokenType() {
		return tokenType;
	}

	public void setTokenType(TokenType tokenType) {
		this.tokenType = tokenType;
	}

	public String getGeneratedTokenHeaderName() {
		return generatedTokenHeaderName;
	}

	public void setGeneratedTokenHeaderName(String generatedTokenHeaderName) {
		this.generatedTokenHeaderName = generatedTokenHeaderName;
	}


	public Boolean getAllowCredentials() {
		return allowCredentials;
	}

	public void setAllowCredentials(Boolean allowCredentials) {
		this.allowCredentials = allowCredentials;
	}

	public static TokenConfiguration getDefaultUaaTokenConfiguration() {
		return DEFAULT_UAA_TOKEN_CONFIGURATION;
	}

	public static TokenConfiguration getDefaultBearerTokenConfiguration() {
		return DEFAULT_BEARER_TOKEN_CONFIGURATION;
	}

	public static TokenConfiguration getDefaultAPIKeyTokenConfiguration() {
		return DEFAULT_API_KEY_TOKEN_CONFIGURATION;
	}

	@Override public String toString() {
		return "TokenConfiguration{" +
			"authorizationHeaderName='" + authorizationHeaderName + '\'' +
			", tokenType=" + tokenType +
			", generatedTokenHeaderName='" + generatedTokenHeaderName + '\'' +
			", allowCredentials=" + allowCredentials +
			'}';
	}

	public static final class Builder {
		private String authorizationHeaderName;
		private TokenType tokenType;
		private String generatedTokenHeaderName;
		private Boolean allowCredentials = false;

		private Builder() {
		}

		public Builder withAuthorizationHeaderName(String authorizationHeaderName) {
			this.authorizationHeaderName = authorizationHeaderName;
			return this;
		}

		public Builder withTokenType(TokenType tokenType) {
			this.tokenType = tokenType;
			return this;
		}

		public Builder withGeneratedTokenHeaderName(String generatedTokenHeaderName) {
			this.generatedTokenHeaderName = generatedTokenHeaderName;
			return this;
		}

		public Builder withAllowCredentials(Boolean allowCredentials) {
			this.allowCredentials = allowCredentials;
			return this;
		}

		public TokenConfiguration build() {
			return new TokenConfiguration(this);
		}
	}

	private static final TokenConfiguration DEFAULT_UAA_TOKEN_CONFIGURATION =
		new TokenConfiguration.Builder()
			.withAuthorizationHeaderName(HttpHeaders.AUTHORIZATION)
			.withTokenType(TokenType.UAABEARER)
			.withAllowCredentials(false)
			.withGeneratedTokenHeaderName(UAAAuthenticationSuccessHandler.TOKEN_KEY)
			.build();

	private static final TokenConfiguration DEFAULT_BEARER_TOKEN_CONFIGURATION =
		new TokenConfiguration.Builder()
			.withAuthorizationHeaderName(HttpHeaders.AUTHORIZATION)
			.withTokenType(TokenType.BEARER)
			.build();

	private static final TokenConfiguration DEFAULT_API_KEY_TOKEN_CONFIGURATION =
		new TokenConfiguration.Builder()
			.withAuthorizationHeaderName(HttpHeaders.AUTHORIZATION)
			.withTokenType(TokenType.APIKEY)
			.build();
}
