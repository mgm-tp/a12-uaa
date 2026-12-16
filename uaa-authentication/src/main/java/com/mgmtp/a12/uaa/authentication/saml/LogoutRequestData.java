// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml;

import java.io.Serializable;
import java.time.Instant;

import jakarta.annotation.Generated;

import org.springframework.security.saml2.provider.service.authentication.logout.Saml2LogoutRequest;

public class LogoutRequestData implements Serializable {

	private Saml2LogoutRequest logoutRequest;
	private String jwtToken;
	private Instant expirationDate;

	@Generated("SparkTools")
	private LogoutRequestData(Builder builder) {
		this.logoutRequest = builder.logoutRequest;
		this.jwtToken = builder.jwtToken;
		this.expirationDate = builder.expirationDate;
	}

	public Saml2LogoutRequest getLogoutRequest() {
		return logoutRequest;
	}

	public String getJwtToken() {
		return jwtToken;
	}

	public Instant getExpirationDate() {
		return expirationDate;
	}

	@Generated("SparkTools")
	public static Builder builderFrom(LogoutRequestData loginRequestData) {
		return new Builder(loginRequestData);
	}

	@Generated("SparkTools")
	public static final class Builder {
		private Saml2LogoutRequest logoutRequest;
		private String jwtToken;
		private Instant expirationDate = Instant.now();

		public Builder(Saml2LogoutRequest logoutRequest, String jwtToken) {
			this.logoutRequest = logoutRequest;
			this.jwtToken = jwtToken;
		}

		private Builder(LogoutRequestData loginRequestData) {
			this.logoutRequest = loginRequestData.logoutRequest;
			this.jwtToken = loginRequestData.jwtToken;
			this.expirationDate = loginRequestData.expirationDate;
		}

		public Builder withExpirationDate(Instant expirationDate) {
			this.expirationDate = expirationDate;
			return this;
		}

		public LogoutRequestData build() {
			return new LogoutRequestData(this);
		}
	}

}