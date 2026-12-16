// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authentication.jwt.JwtTokenData;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenVerifier.TokenValidationResult;
import com.mgmtp.a12.uaa.authentication.log.internal.SensitiveValues;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalCreator;

public class JwtAuthenticationProvider implements AuthenticationProvider {

	private static final Logger LOGGER = LoggerFactory.getLogger(JwtAuthenticationProvider.class);

	private PrincipalCreator<? extends UserDetails> jwtTokenPrincipalCreator;

	private JwtTokenVerifier jwtTokenVerifier;

	public JwtAuthenticationProvider(PrincipalCreator<? extends UserDetails> jwtTokenPrincipalCreator, JwtTokenVerifier jwtTokenVerifier) {
		this.jwtTokenPrincipalCreator = jwtTokenPrincipalCreator;
		this.jwtTokenVerifier = jwtTokenVerifier;
	}

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		JwtAuthenticationToken jwtToken = (JwtAuthenticationToken) authentication;

		TokenValidationResult tokenValidation = jwtTokenVerifier.validateToken(jwtToken.getAccessToken());
		tokenValidation.doErrorLog(LOGGER, Level.WARN, "JWT authentication rejected an invalid token");
		if (!tokenValidation.valid()) {
			throw new BadCredentialsException("Invalid JWT token [%s] %s"
				.formatted(SensitiveValues.maskToken(jwtToken.getAccessToken()), tokenValidation.describe()));
		}

		JwtTokenData tokenData = jwtTokenVerifier.unpackToken(jwtToken.getAccessToken());
		UserDetails principal = jwtTokenPrincipalCreator.createPrincipal(tokenData);
		if (principal != null) {
			UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
			return auth;
		}
		return null;
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return JwtAuthenticationToken.class.isAssignableFrom(authentication);
	}

}
