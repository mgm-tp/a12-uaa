// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.oauth2.internal;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;

public class OpaqueTokenValidator implements OAuth2TokenValidator<Jwt> {
	private OpaqueTokenIntrospector introspector;

	public OpaqueTokenValidator(OpaqueTokenIntrospector introspector) {
		this.introspector = introspector;
	}

	@Override
	public OAuth2TokenValidatorResult validate(Jwt token) {
		try {
			introspector.introspect(token.getTokenValue());
		} catch (Exception e) {
			OAuth2Error oAuth2Error = createOAuth2Error("Token is not activate");
			return OAuth2TokenValidatorResult.failure(oAuth2Error);
		}
		return OAuth2TokenValidatorResult.success();
	}

	private OAuth2Error createOAuth2Error(String reason) {
		return new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN, reason, "https://datatracker.ietf.org/doc/html/rfc7009");
	}

}
