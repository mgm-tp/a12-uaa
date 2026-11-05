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
package com.mgmtp.a12.uaa.authentication.pat.keycloak.internal;

import java.util.Collection;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.mgmtp.a12.uaa.authentication.pat.PatGrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakPatProperties;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserLoader;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserRecord;

/**
 * Resolves the authorities of a PAT principal from the token owner's current Keycloak realm roles, so a role change in
 * Keycloak takes effect for every existing token of that user as soon as the cache entry is gone.
 */
public class KeycloakPatGrantedAuthorityConverter implements PatGrantedAuthorityConverter {

	private static final Logger LOGGER = LoggerFactory.getLogger(KeycloakPatGrantedAuthorityConverter.class);

	private final KeycloakUserRecordCache userRecordCache;

	private final KeycloakUserLoader userLoader;

	private final KeycloakPatProperties properties;

	public KeycloakPatGrantedAuthorityConverter(KeycloakUserRecordCache userRecordCache,
			KeycloakUserLoader userLoader, KeycloakPatProperties properties) {
		this.userRecordCache = userRecordCache;
		this.userLoader = userLoader;
		this.properties = properties;
	}

	@Override
	public Collection<? extends GrantedAuthority> convert(PatTokenRecord record) {
		KeycloakUserRecord user = userRecordCache.get(record.getUsername(), userLoader);
		if (user.isUnknown()) {
			LOGGER.debug("No Keycloak user for token [{}], resolving to no authorities", record.getTokenId());
			return List.of();
		}
		return user.roles().stream()
			.map(name -> properties.getAuthorityPrefix() + name)
			.distinct()
			.map(SimpleGrantedAuthority::new)
			.map(GrantedAuthority.class::cast)
			.toList();
	}
}
