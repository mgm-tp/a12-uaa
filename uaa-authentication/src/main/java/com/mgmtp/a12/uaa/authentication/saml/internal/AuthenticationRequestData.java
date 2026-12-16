// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import java.io.Serializable;
import java.time.Instant;

import jakarta.annotation.Generated;

import org.springframework.security.saml2.provider.service.authentication.AbstractSaml2AuthenticationRequest;

public class AuthenticationRequestData implements Serializable {

	private AbstractSaml2AuthenticationRequest samlAuthenticationRequest;
	private Instant creationDate;

	@Generated("SparkTools")
	private AuthenticationRequestData(Builder builder) {
		this.samlAuthenticationRequest = builder.samlauAuthenticationRequest;
		this.creationDate = builder.creationDate;
	}

	public AbstractSaml2AuthenticationRequest getSamlAuthenticationRequest() {
		return samlAuthenticationRequest;
	}

	public Instant getCreationDate() {
		return creationDate;
	}

	@Generated("SparkTools")
	public static Builder builder() {
		return new Builder();
	}

	@Generated("SparkTools")
	public static Builder builderFrom(AuthenticationRequestData authenticationRequestData) {
		return new Builder(authenticationRequestData);
	}

	@Generated("SparkTools")
	public static final class Builder {
		private AbstractSaml2AuthenticationRequest samlauAuthenticationRequest;
		private Instant creationDate;

		private Builder() {
		}

		private Builder(AuthenticationRequestData authenticationRequestData) {
			this.samlauAuthenticationRequest = authenticationRequestData.samlAuthenticationRequest;
			this.creationDate = authenticationRequestData.creationDate;
		}

		public Builder withSamlauAuthenticationRequest(AbstractSaml2AuthenticationRequest samlauAuthenticationRequest) {
			this.samlauAuthenticationRequest = samlauAuthenticationRequest;
			return this;
		}

		public Builder withCreationDate(Instant creationDate) {
			this.creationDate = creationDate;
			return this;
		}

		public AuthenticationRequestData build() {
			return new AuthenticationRequestData(this);
		}
	}

}
