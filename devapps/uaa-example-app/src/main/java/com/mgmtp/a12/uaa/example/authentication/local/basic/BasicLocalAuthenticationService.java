// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.example.authentication.local.basic;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import jakarta.inject.Inject;

import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.local.LocalAuthenticationService;
import com.mgmtp.a12.uaa.authentication.local.UAAExtendedPrincipalDataLoader;
import com.mgmtp.a12.uaa.example.principal.basic.BasicPrincipal;

@Component
@Profile("!principal")
@ConditionalOnAuthentication(AuthenticationType.LOCAL)
public class BasicLocalAuthenticationService implements LocalAuthenticationService<BasicPrincipal> {

	private static final List<String> VALID_CREDENTIALS = Arrays.asList("admin", "thomas");

	@Inject
	private UAAExtendedPrincipalDataLoader extendedPrincipalDataLoader;

	@Override
	public BasicPrincipal authenticate(String userName, String rawPassword) {
		if (isCredentialsValid(userName, rawPassword)) {
			return new BasicPrincipal(userName, rawPassword, Collections.emptyList(), extendedPrincipalDataLoader.loadExtendedPrincipalData(userName));
		}
		throw new BadCredentialsException("Invalid credentials for %s".formatted(userName));
	}

	private boolean isCredentialsValid(String userName, String rawPassword) {
		return VALID_CREDENTIALS.stream()
			.filter(credential -> credential.equals(userName))
			.anyMatch(credential -> credential.equals(rawPassword));
	}
}
