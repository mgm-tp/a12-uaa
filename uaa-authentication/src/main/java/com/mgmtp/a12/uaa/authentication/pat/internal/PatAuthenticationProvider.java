/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED "AS IS" AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
package com.mgmtp.a12.uaa.authentication.pat.internal;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.mgmtp.a12.uaa.authentication.pat.PatAuthentication;
import com.mgmtp.a12.uaa.authentication.pat.PatConverter;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;
import com.mgmtp.a12.uaa.authentication.pat.PatVerificationCheck;

public class PatAuthenticationProvider implements AuthenticationProvider {

	private static final String INVALID_TOKEN_MSG = "Invalid or expired PAT";

	private final PatTokenStore tokenStore;
	private final PatConverter patConverter;
	private final PasswordEncoder passwordEncoder;
	private final List<PatVerificationCheck> verificationChecks;
	private final Duration markUsedThrottleInterval;
	private final String tokenPrefix;

	public PatAuthenticationProvider(PatTokenStore tokenStore, PatConverter patConverter,
			PasswordEncoder passwordEncoder, List<PatVerificationCheck> verificationChecks,
			Duration markUsedThrottleInterval, String tokenPrefix) {
		this.tokenStore = tokenStore;
		this.patConverter = patConverter;
		this.passwordEncoder = passwordEncoder;
		this.verificationChecks = verificationChecks;
		this.markUsedThrottleInterval = markUsedThrottleInterval;
		this.tokenPrefix = tokenPrefix;
	}

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		PatAuthenticationToken token = (PatAuthenticationToken) authentication;
		String rawToken = token.getRawToken();

		PatTokenParts parts = PatTokenParts.parse(rawToken, tokenPrefix)
				.orElseThrow(() -> new BadCredentialsException(INVALID_TOKEN_MSG));

		PatTokenRecord record = tokenStore.findById(parts.tokenId())
				.orElseThrow(() -> new BadCredentialsException(INVALID_TOKEN_MSG));

		if (!passwordEncoder.matches(parts.secret(), record.getSecretHash())) {
			throw new BadCredentialsException(INVALID_TOKEN_MSG);
		}
		if (record.isRevoked()) {
			throw new BadCredentialsException(INVALID_TOKEN_MSG);
		}
		if (record.isExpired()) {
			throw new BadCredentialsException(INVALID_TOKEN_MSG);
		}

		UserDetails principal = patConverter.convert(record);
		if (!principal.isEnabled()) {
			throw new DisabledException("User account is disabled");
		}
		if (!principal.isAccountNonLocked()) {
			throw new LockedException("User account is locked");
		}

		HttpServletRequest httpRequest = getCurrentRequest();
		if (httpRequest != null) {
			for (PatVerificationCheck check : verificationChecks) {
				check.check(record, httpRequest);
			}
		}

		markUsed(record, Instant.now());

		return new PatAuthentication(record.getTokenId(), principal, principal.getAuthorities());
	}

	@Override
	public boolean supports(Class<?> authentication) {
		return PatAuthenticationToken.class.isAssignableFrom(authentication);
	}

	/**
	 * Records the successful use on the token record. The write is throttled by
	 * {@code mgmtp.a12.uaa.authentication.pat.mark-used-throttle-interval} so a token used on every request causes at
	 * most one store update per interval instead of one per request.
	 */
	private void markUsed(PatTokenRecord record, Instant usedAt) {
		Instant lastUsedAt = record.getLastUsedAt();
		if (lastUsedAt != null && !lastUsedAt.plus(markUsedThrottleInterval).isBefore(usedAt)) {
			return;
		}
		record.setLastUsedAt(usedAt);
		tokenStore.update(record);
	}

	private HttpServletRequest getCurrentRequest() {
		try {
			return ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
		} catch (Exception e) {
			return null;
		}
	}
}
