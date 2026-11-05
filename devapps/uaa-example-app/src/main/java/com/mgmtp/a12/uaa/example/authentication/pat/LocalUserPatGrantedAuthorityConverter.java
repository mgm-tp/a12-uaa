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
package com.mgmtp.a12.uaa.example.authentication.pat;

import java.util.Collection;
import java.util.List;

import jakarta.inject.Inject;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.pat.PatGrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.user.LocalUser;
import com.mgmtp.a12.uaa.authentication.user.LocalUserManager;

/**
 * Resolves the authorities of a personal access token from the token owner's <em>current</em> local user entry.
 * <p>
 * Requires the local user store, so the {@code pat} profile only runs in a group that also activates {@code local} — the
 * {@link LocalUserManager} injected here needs {@code principal.local-config.user-resources}. A project pairing PAT with
 * a different primary type replaces this bean with one that reads its own user source.
 * <p>
 * A token carries no authorities of its own, so removing a role from the user takes effect for every token of that user
 * on the next request. Without such a bean a token authenticates but carries no authority at all, and every
 * {@code hasUAAPermission(…)} check answers 403.
 * <p>
 * Active only while {@value PatPrincipalSource#KEYCLOAK_PRINCIPALS_PROPERTY} is {@code false}. With {@code true} this
 * bean steps aside and {@code uaa-authentication-pat-keycloak} resolves roles and attributes from the realm instead;
 * both must not be active at once, since the Keycloak converter backs off for this one.
 */
@Component
@ConditionalOnAuthentication(AuthenticationType.PERSONAL_ACCESS_TOKEN)
@ConditionalOnProperty(
		name = PatPrincipalSource.KEYCLOAK_PRINCIPALS_PROPERTY,
		havingValue = "false",
		matchIfMissing = true)
public class LocalUserPatGrantedAuthorityConverter implements PatGrantedAuthorityConverter {

	private static final Logger LOGGER = LoggerFactory.getLogger(LocalUserPatGrantedAuthorityConverter.class);

	@Inject
	private LocalUserManager localUserManager;

	@Override
	public Collection<? extends GrantedAuthority> convert(PatTokenRecord record) {
		LocalUser localUser = localUserManager.findLocalUser(record.getUsername());
		if (localUser == null) {
			LOGGER.warn("No local user [{}] for personal access token [{}], resolving to no authorities",
					record.getUsername(), record.getTokenId());
			return List.of();
		}
		return localUser.getAuthorities().stream()
			.map(SimpleGrantedAuthority::new)
			.map(GrantedAuthority.class::cast)
			.toList();
	}
}
