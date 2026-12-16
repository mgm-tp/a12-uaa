// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.event.Level;
import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenGenerator;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenVerifier;

/**
 * Service for operations with UAA Access Token
 *
 */
public class JwtTokenService {

	private static final Logger LOGGER = LoggerFactory.getLogger(JwtTokenService.class);

	@Inject
	private JwtTokenGenerator jwtTokenGeneratorSupport;

	@Inject
	private JwtTokenVerifier jwtTokenVerifier;

	@Inject
	private JwtTokenStorage jwtTokenStorage;

	/**
	 * Generate JWT token from given principal object.
	 *
	 * @param userDetails principal data
	 */
	public JwtTokenData generateToken(UserDetails userDetails) {
		return jwtTokenGeneratorSupport.generateToken(userDetails);
	}

	/**
	 * Using internal uaa token support to check token is valid or not
	 * (check token expired and token blacklist)
	 *
	 * @param token token string
	 * @return true/false
	 */
	public Boolean isTokenValid(String token) {
		JwtTokenVerifier.TokenValidationResult tokenValidation = jwtTokenVerifier.validateToken(token);
		tokenValidation.doErrorLog(LOGGER, Level.WARN, "Token is invalid");
		return tokenValidation.valid();
	}

	/**
	 * Remove the token by storing to blacklist
	 *
	 * @param token token string
	 */
	public void invalidToken(String token) {
		jwtTokenStorage.storeToken(token);
	}

	/**
	 * Unpack given token content.
	 */
	public JwtTokenData unpackToken(String token) {
		return jwtTokenVerifier.unpackToken(token);
	}

}
