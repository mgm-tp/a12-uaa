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

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authentication.pat.PatGrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserLoader;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserRecord;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalProcessor;
import com.mgmtp.a12.uaa.authentication.principal.pat.internal.PatPrincipalConverter;

/**
 * Builds the PAT principal as {@link PatPrincipalConverter} does, but rejects the authentication when the token owner is
 * disabled or no longer exists in the realm — state the token record itself cannot carry.
 */
public class KeycloakPatPrincipalConverter extends PatPrincipalConverter {

	private static final Logger LOGGER = LoggerFactory.getLogger(KeycloakPatPrincipalConverter.class);

	private final KeycloakUserRecordCache userRecordCache;

	private final KeycloakUserLoader userLoader;

	public KeycloakPatPrincipalConverter(PrincipalProcessor principalProcessor,
			Optional<PatGrantedAuthorityConverter> authorityConverter, KeycloakUserRecordCache userRecordCache,
			KeycloakUserLoader userLoader) {
		super(principalProcessor, authorityConverter);
		this.userRecordCache = userRecordCache;
		this.userLoader = userLoader;
	}

	@Override
	public UserDetails convert(PatTokenRecord record) {
		KeycloakUserRecord user = userRecordCache.get(record.getUsername(), userLoader);
		if (user.isUnknown()) {
			LOGGER.warn("No Keycloak user [{}] for token [{}], rejecting the authentication", record.getUsername(),
					record.getTokenId());
			throw new DisabledException("User account is disabled");
		}
		if (!user.enabled()) {
			LOGGER.debug("Keycloak user [{}] is disabled, rejecting token [{}]", record.getUsername(),
					record.getTokenId());
			throw new DisabledException("User account is disabled");
		}
		return super.convert(record);
	}
}
