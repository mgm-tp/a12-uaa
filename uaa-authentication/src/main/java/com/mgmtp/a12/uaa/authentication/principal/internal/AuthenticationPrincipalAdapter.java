// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.internal;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;

import com.mgmtp.a12.uaa.authentication.local.UAAExtendedPrincipalDataLoader;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalAdapter;
import com.mgmtp.a12.uaa.authentication.principal.UAAPrincipal;

public class AuthenticationPrincipalAdapter implements PrincipalAdapter<UAAPrincipal<Object>> {

	private static final Logger LOGGER = LoggerFactory.getLogger(AuthenticationPrincipalAdapter.class);

	@Inject
	private Optional<UAAExtendedPrincipalDataLoader> extendedPrincipalDataLoader;

	@Override
	public UAAPrincipal<Object> createPrincipal(String userName, Collection<? extends GrantedAuthority> authorities) {
		LOGGER.debug("Creating principal [{}] by factory [{}]", userName, getClass().getName());
		Object extendedPrincipalData = extendedPrincipalDataLoader.map(loader -> loader.loadExtendedPrincipalData(userName)).orElse(null);
		authorities = Optional.ofNullable(authorities)
			.orElse(Collections.emptyList());
		return new UAAPrincipal<>(userName, "***", authorities, extendedPrincipalData);
	}
}
