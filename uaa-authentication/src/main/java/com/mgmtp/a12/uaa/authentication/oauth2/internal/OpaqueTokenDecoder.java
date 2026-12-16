// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.oauth2.internal;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.introspection.OpaqueTokenIntrospector;

import com.nimbusds.jwt.JWT;
import com.nimbusds.jwt.JWTClaimsSet;

import reactor.core.publisher.Mono;

public class OpaqueTokenDecoder implements JwtDecoder {
	private NimbusReactiveJwtDecoder jwtDecoder;

	public OpaqueTokenDecoder(OpaqueTokenIntrospector introspector) {
		jwtDecoder = new NimbusReactiveJwtDecoder(new ParseOnlyJWTProcessor());
		jwtDecoder.setJwtValidator(new OpaqueTokenValidator(introspector));
	}

	@Override
	public Jwt decode(String token) throws JwtException {
		return this.jwtDecoder.decode(token).block();
	}

	private static class ParseOnlyJWTProcessor implements Converter<JWT, Mono<JWTClaimsSet>> {
		public Mono<JWTClaimsSet> convert(JWT jwt) {
			try {
				return Mono.just(jwt.getJWTClaimsSet());
			} catch (Exception ex) {
				return Mono.error(ex);
			}
		}
	}
}
