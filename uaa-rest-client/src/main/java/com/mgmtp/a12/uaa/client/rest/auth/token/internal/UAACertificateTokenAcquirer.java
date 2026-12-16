// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.auth.token.internal;

import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;

import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.http.HttpHeaders;

import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationData;
import com.mgmtp.a12.uaa.client.rest.auth.TokenAcquirer;

public class UAACertificateTokenAcquirer implements TokenAcquirer {

	private static final Logger LOGGER = LoggerFactory.getLogger(UAACertificateTokenAcquirer.class);

	private String pathResource;
	private TokenType tokenType;

	public UAACertificateTokenAcquirer(String pathResource) {
		this.pathResource = pathResource;
	}

	public UAACertificateTokenAcquirer(String pathResource, TokenType tokenType) {
		this.pathResource = pathResource;
		this.tokenType = tokenType;
	}

	@Override
	public AuthorizationData acquireToken() {
		try (InputStream inputStream = new DefaultResourceLoader().getResource(pathResource).getInputStream()) {
			byte[] bytes = IOUtils.toByteArray(inputStream);
			String keyStore = Base64.getEncoder().encodeToString(bytes);
			LOGGER.info("The certificate has been acquired from [{}]", pathResource);
			AuthorizationData authorizationData = new AuthorizationData(keyStore, tokenType, null, (Integer) null);
			//for Certificate and API_KEY we use static key store for caching
			authorizationData.setUniqueUserIdentification(null);
			return authorizationData;
		} catch (IOException e) {
			throw new IllegalStateException("Cannot get the key store from the configured resource [%s] for the token type [%s]"
				.formatted(pathResource, tokenType), e);
		}
	}

	@Override
	public void releaseToken(AuthorizationData authorizationData, HttpHeaders hedars) {
		// nothing to do
	}

}
