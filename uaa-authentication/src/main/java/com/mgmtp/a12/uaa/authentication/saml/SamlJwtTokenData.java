// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml;

import java.io.Serializable;
import java.time.Instant;

import jakarta.annotation.Generated;

import org.springframework.util.Assert;

import com.mgmtp.a12.uaa.authentication.log.internal.SensitiveValues;

public class SamlJwtTokenData implements Serializable {

	private String accessToken;
	private Instant expirationTime;
	private String sessionId;

	@Generated("SparkTools")
	private SamlJwtTokenData(Builder builder) {
		this.accessToken = builder.accessToken;
		this.expirationTime = builder.expirationTime;
		this.sessionId = builder.sessionId;
	}

	public Instant getExpirationTime() {
		return expirationTime;
	}

	public String getAccessToken() {
		return accessToken;
	}

	public String getSessionId() {
		return sessionId;
	}

	@Override
	public String toString() {
		return "JwtTokenData [accessToken=" + SensitiveValues.maskToken(accessToken) + ", expirationTime=" + expirationTime + ", sessionId=" + sessionId + "]";
	}

	/**
	 * Creates a builder to build {@link SamlJwtTokenData} and initialize it with the given object.
	 * 
	 * @param jwtTokenData to initialize the builder with
	 * @return created builder
	 */
	@Generated("SparkTools")
	public static Builder builderFrom(SamlJwtTokenData jwtTokenData) {
		return new Builder(jwtTokenData);
	}

	/**
	 * Builder to build {@link SamlJwtTokenData}.
	 */
	@Generated("SparkTools")
	public static final class Builder {
		private String accessToken;
		private Instant expirationTime;
		private String sessionId;

		public Builder(String accessToken) {
			this.accessToken = accessToken;
		}

		private Builder(SamlJwtTokenData jwtTokenData) {
			this.accessToken = jwtTokenData.accessToken;
			this.expirationTime = jwtTokenData.expirationTime;
		}

		public Builder withExpirationTime(Instant expirationTime) {
			this.expirationTime = expirationTime;
			return this;
		}

		public Builder withSessionId(String sessionId) {
			this.sessionId = sessionId;
			return this;
		}

		public SamlJwtTokenData build() {
			Assert.notNull(expirationTime, "Please specify expirationTime");
			return new SamlJwtTokenData(this);
		}
	}

}