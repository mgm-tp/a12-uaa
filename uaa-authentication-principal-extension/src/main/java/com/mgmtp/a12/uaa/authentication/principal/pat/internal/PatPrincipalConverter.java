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
package com.mgmtp.a12.uaa.authentication.principal.pat.internal;

import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authentication.pat.PatConverter;
import com.mgmtp.a12.uaa.authentication.pat.PatGrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalProcessor;

/**
 * Default {@link PatConverter}: resolves the authorities through {@link PatGrantedAuthorityConverter} and lets
 * {@link PrincipalProcessor} build the principal, with the {@link PatTokenRecord} as the data payload.
 * <p>
 * The contract a project implements is {@link PatConverter}.
 */
public class PatPrincipalConverter implements PatConverter {

	private static final Logger LOGGER = LoggerFactory.getLogger(PatPrincipalConverter.class);

	private final PrincipalProcessor principalProcessor;
	private final Optional<PatGrantedAuthorityConverter> authorityConverter;

	public PatPrincipalConverter(PrincipalProcessor principalProcessor,
			Optional<PatGrantedAuthorityConverter> authorityConverter) {
		this.principalProcessor = principalProcessor;
		this.authorityConverter = authorityConverter;
	}

	@Override
	public UserDetails convert(PatTokenRecord record) {
		LOGGER.debug("Creating PAT principal for user [{}]", record.getUsername());
		Collection<? extends GrantedAuthority> authorities = authorityConverter
				.map(c -> c.convert(record))
				.orElse(Collections.emptyList());
		return principalProcessor.createPrincipal(record.getUsername(), authorities, record);
	}
}
