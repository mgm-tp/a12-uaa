// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.apikey.internal;

import java.security.cert.X509Certificate;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authentication.apikey.APIKeyConverter;
import com.mgmtp.a12.uaa.authentication.apikey.APIKeyValidator;

public class APIKeyAuthenticationProvider implements AuthenticationProvider {

	private APIKeyConverter apiKeyConverter;
	private RootCAManager rootCAManager;
	private APIKeyValidator apiKeyValidator;

	public APIKeyAuthenticationProvider(APIKeyConverter apiKeyConverter, RootCAManager rootCAManager,
		APIKeyValidator apiKeyValidator) {
		this.apiKeyConverter = apiKeyConverter;
		this.rootCAManager = rootCAManager;
		this.apiKeyValidator = apiKeyValidator;
	}

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		APIKeyAuthenticationToken authToken = (APIKeyAuthenticationToken) authentication;
		X509Certificate apiKey = APIKeyUtils.getX509Certificate(authToken.getApiKey());
		apiKeyValidator.validate(apiKey, rootCAManager.getRootCAs());
		UserDetails userDetails = apiKeyConverter.convert(apiKey);
		if (userDetails != null) {
			return new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
		}
		return null;
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return APIKeyAuthenticationToken.class.isAssignableFrom(authentication);
	}

}
