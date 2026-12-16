// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml;

import java.time.Instant;

import jakarta.annotation.Generated;

public class AuthorizationCodeData {

	private String authorizationCode;
	private String accessToken;
	private Instant generatedTime;

	@Generated("SparkTools")
	private AuthorizationCodeData(Builder builder) {
		this.authorizationCode = builder.authorizationCode;
		this.accessToken = builder.accessToken;
		this.generatedTime = builder.generatedTime;
	}

	public String getAuthorizationCode() {
		return authorizationCode;
	}

	public void setAuthorizationCode(String code) {
		this.authorizationCode = code;
	}

	public Instant getGeneratedTime() {
		return generatedTime;
	}

	public void setGeneratedTime(Instant generated) {
		this.generatedTime = generated;
	}

	public String getAccessToken() {
		return accessToken;
	}

	public void setAccessToken(String accessToken) {
		this.accessToken = accessToken;
	}

	/**
	 * Creates a builder to build {@link AuthorizationCodeData} and initialize it with the given object.
	 * @param authorizationCodeData to initialize the builder with
	 * @return created builder
	 */
	@Generated("SparkTools")
	public static Builder builderFrom(AuthorizationCodeData authorizationCodeData) {
		return new Builder(authorizationCodeData);
	}

	/**
	 * Builder to build {@link AuthorizationCodeData}.
	 */
	@Generated("SparkTools")
	public static final class Builder {
		private String authorizationCode;
		private String accessToken;
		private Instant generatedTime;

		public Builder(String authorizationCode, String accessToken) {
			this.authorizationCode = authorizationCode;
			this.accessToken = accessToken;
		}

		private Builder(AuthorizationCodeData authorizationCodeData) {
			this.authorizationCode = authorizationCodeData.authorizationCode;
			this.accessToken = authorizationCodeData.accessToken;
			this.generatedTime = authorizationCodeData.generatedTime;
		}

		public Builder withGeneratedTime(Instant generatedTime) {
			this.generatedTime = generatedTime;
			return this;
		}

		public AuthorizationCodeData build() {
			return new AuthorizationCodeData(this);
		}
	}

}