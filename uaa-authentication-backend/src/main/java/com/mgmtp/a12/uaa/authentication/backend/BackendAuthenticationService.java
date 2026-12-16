// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.backend;

import java.util.function.Supplier;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

/**
 * Provide an API for backend authentication. The API is optional and preferred approach is annotation based {@link Authenticated}
 *
 */
public class BackendAuthenticationService {

	private static final Logger LOGGER = LoggerFactory.getLogger(BackendAuthenticationService.class);

	private boolean enabled = false;

	@Inject
	private AuthenticatedUserLoader backendUserLoader;

	public BackendAuthenticationService(boolean enabled) {
		this.enabled = enabled;
	}

	public <T> T executeWithBackendAuthentication(String userName, Supplier<T> function) {
		if (!enabled) {
			LOGGER.error("@Authenticated is not enabled.");
			throw new AccessDeniedException("Backend authentication is disabled");
		}
		Authentication originalAuthentication = SecurityContextHolder.getContext().getAuthentication();
		try {
			UserDetails backendUser = backendUserLoader.loadUser(userName);
			LOGGER.debug("Using user [{}] for backend authentication with strategy [{}]", backendUser.getUsername(),
				SecurityContextHolder.getContextHolderStrategy().getClass().getSimpleName());
			Authentication authentication = new UsernamePasswordAuthenticationToken(backendUser, "***", backendUser.getAuthorities());
			SecurityContextHolder.getContext().setAuthentication(authentication);
			return function.get();
		} finally {
			SecurityContextHolder.getContext().setAuthentication(originalAuthentication);
		}
	}

}
