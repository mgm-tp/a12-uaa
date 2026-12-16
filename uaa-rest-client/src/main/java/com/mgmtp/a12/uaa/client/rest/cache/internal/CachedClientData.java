// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.cache.internal;

import java.io.Serializable;

import jakarta.annotation.Generated;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

public class CachedClientData implements Serializable {
	private HttpHeaders headers;
	private HttpStatus statusCode;
	private String statusText;
	private byte[] cachedContent;

	@Generated("SparkTools")
	private CachedClientData(Builder builder) {
		this.headers = builder.headers;
		this.statusCode = builder.statusCode;
		this.statusText = builder.statusText;
		this.cachedContent = builder.cachedContent;
	}

	/**
	 * Creates builder to build {@link CachedClientData}.
	 * @return created builder
	 */
	@Generated("SparkTools")
	public static Builder builder() {
		return new Builder();
	}

	/**
	 * Creates a builder to build {@link CachedClientData} and initialize it with the given object.
	 * @param cachedClientData to initialize the builder with
	 * @return created builder
	 */
	@Generated("SparkTools")
	public static Builder builderFrom(CachedClientData cachedClientData) {
		return new Builder(cachedClientData);
	}

	public HttpHeaders getHeaders() {
		return headers;
	}

	public void setHeaders(HttpHeaders headers) {
		this.headers = headers;
	}

	public HttpStatus getStatusCode() {
		return statusCode;
	}

	public void setStatusCode(HttpStatus statusCode) {
		this.statusCode = statusCode;
	}

	public String getStatusText() {
		return statusText;
	}

	public void setStatusText(String statusText) {
		this.statusText = statusText;
	}

	public byte[] getCachedContent() {
		return cachedContent;
	}

	public void setCachedContent(byte[] cachedContent) {
		this.cachedContent = cachedContent;
	}

	@Override
	public String toString() {
		return "CachedClientData [headers=" + headers + ", statusCode=" + statusCode + ", statusText=" + statusText + ", cachedContent="
			+ new String(cachedContent) + "]";
	}

	/**
	 * Builder to build {@link CachedClientData}.
	 */
	@Generated("SparkTools")
	public static final class Builder {
		private HttpHeaders headers;
		private HttpStatus statusCode;
		private String statusText;
		private byte[] cachedContent;

		private Builder() {
		}

		private Builder(CachedClientData cachedClientData) {
			this.headers = cachedClientData.headers;
			this.statusCode = cachedClientData.statusCode;
			this.statusText = cachedClientData.statusText;
			this.cachedContent = cachedClientData.cachedContent;
		}

		public Builder withHeaders(HttpHeaders headers) {
			this.headers = headers;
			return this;
		}

		public Builder withStatusCode(HttpStatus statusCode) {
			this.statusCode = statusCode;
			return this;
		}

		public Builder withStatusText(String statusText) {
			this.statusText = statusText;
			return this;
		}

		public Builder withCachedContent(byte[] cachedContent) {
			this.cachedContent = cachedContent;
			return this;
		}

		public CachedClientData build() {
			return new CachedClientData(this);
		}
	}
}
