// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.local.internal;

import java.util.Collections;
import java.util.Objects;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.local.LocalAuthenticationService;
import com.mgmtp.a12.uaa.authentication.security.login.internal.TypedUsernamePasswordAuthenticationToken;

/**
 * Check If the current user has given access right.
 *
 */
public class LocalAuthenticationProvider implements AuthenticationProvider {

	private static final Logger LOGGER = LoggerFactory.getLogger(LocalAuthenticationProvider.class);

	@Inject
	private LocalAuthenticationService<?> localAuthenticationService;

	@Override
	public Authentication authenticate(Authentication authentication) throws AuthenticationException {
		TypedUsernamePasswordAuthenticationToken<?> localToken = (TypedUsernamePasswordAuthenticationToken<?>) authentication;
		if (localToken.getType() != AuthenticationType.LOCAL) {
			return null;
		}
		String userName = Objects.toString(authentication.getPrincipal());
		String rawPassword = Objects.toString(authentication.getCredentials());
		//load local user and validate pwd 
		try {
			Object principal = localAuthenticationService.authenticate(userName, rawPassword);
			TypedUsernamePasswordAuthenticationToken<?> tokenOut =
				new TypedUsernamePasswordAuthenticationToken<Void>(principal, authentication.getCredentials(), AuthenticationType.LOCAL,
					Collections.emptyList());
			return tokenOut;
		} catch (Exception e) {
			LOGGER.warn("Unable to authenticate the user [{}] with the [{}] authentication type using the local authentication service [{}]",
				userName, AuthenticationType.LOCAL, localAuthenticationService.getClass().getName(), e);
			throw new BadCredentialsException("Wrong credentials", e);
		}

	}

	@Override
	public boolean supports(Class<?> authentication) {
		return authentication.equals(TypedUsernamePasswordAuthenticationToken.class);
	}

}
