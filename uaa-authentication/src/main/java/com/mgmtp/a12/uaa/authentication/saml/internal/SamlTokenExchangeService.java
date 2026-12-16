// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import jakarta.inject.Inject;

import org.apache.commons.codec.binary.Base64;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mgmtp.a12.uaa.authentication.jwt.RenewTokenStorage;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenVerifier;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenVerifier.TokenValidationResult;
import com.mgmtp.a12.uaa.authentication.saml.AuthorizationCodeStorage;

public class SamlTokenExchangeService {

	private static final Logger LOGGER = LoggerFactory.getLogger(SamlTokenExchangeService.class);
	private static final Integer CODE_CHALLENGE_EXPIRATION_SECONDS = 15;

	@Inject
	private JwtTokenVerifier jwtTokenVerifier;

	@Inject
	private RenewTokenStorage renewTokenStorage;

	@Inject
	private AuthorizationCodeStorage samlAuthorizationCodeStorage;

	public void authorize(String codeChallenge) {
		String expiration = String.valueOf(calculateExpirationTime());
		renewTokenStorage.storeCodeChallenge(codeChallenge, expiration);
	}

	public Optional<String> verifyAndClaimToken(String codeVerifier, String authCode) {
		String codeChallenge = generateCodeChallenge(codeVerifier);
		Optional<String> jwtToken = samlAuthorizationCodeStorage.loadAccessTokenByAuthorizationCode(authCode);
		boolean isCodeChallengeValid = isCodeChallengeValid(codeChallenge);
		boolean isTokenPresent = jwtToken.isPresent();
		TokenValidationResult tokenValidation = jwtToken.map(jwtTokenVerifier::validateToken).orElse(null);
		boolean isTokenValid = tokenValidation != null && tokenValidation.valid();
		boolean isValid = isCodeChallengeValid && isTokenPresent && isTokenValid;
		renewTokenStorage.removeCodeChallenge(codeChallenge);
		if (!isValid) {
			String message = "Cannot claim token: [isCodeChallengeValid: %s, isTokenPresent: %s, isTokenValid: %s]%s"
				.formatted(isCodeChallengeValid, isTokenPresent, isTokenValid,
					tokenValidation == null ? "" : " " + tokenValidation.describe());
			if (tokenValidation != null && tokenValidation.cause() != null) {
				LOGGER.warn(message, tokenValidation.cause());
			} else {
				LOGGER.warn(message);
			}
		}
		return isValid ? jwtToken : Optional.empty();
	}

	private Long calculateExpirationTime() {
		Instant now = Instant.now();
		return now.plus(Duration.ofSeconds(CODE_CHALLENGE_EXPIRATION_SECONDS)).toEpochMilli();
	}

	public Boolean isCodeChallengeValid(String codeChallenge) {
		Optional<String> loadValueByCodeChallenge = renewTokenStorage.loadCodeChallenge(codeChallenge);
		return loadValueByCodeChallenge.isPresent() && Instant.ofEpochMilli(Long.parseLong(loadValueByCodeChallenge.get())).isAfter(Instant.now());
	}

	private String generateCodeChallenge(String codeVerifier) {
		String codeChallenge = null;
		try {
			byte[] bytes = codeVerifier.getBytes(StandardCharsets.US_ASCII);
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			md.update(bytes, 0, bytes.length);
			byte[] digest = md.digest();
			codeChallenge = Base64.encodeBase64URLSafeString(digest);
		} catch (NoSuchAlgorithmException e) {
			LOGGER.debug("Code challenge generating failed.");
		}
		return codeChallenge;
	}
}
