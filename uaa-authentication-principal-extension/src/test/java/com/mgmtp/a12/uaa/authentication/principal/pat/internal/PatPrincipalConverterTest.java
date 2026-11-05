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

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authentication.pat.PatGrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalProcessor;

@ExtendWith(MockitoExtension.class)
class PatPrincipalConverterTest {

	@Mock
	private PrincipalProcessor principalProcessor;

	@Mock
	private PatGrantedAuthorityConverter authorityConverter;

	@Mock
	private AbstractExtendedPrincipal<?> principal;

	@Test
	void handsTheAuthoritiesOfTheConverterToThePrincipalProcessor() {
		PatTokenRecord record = record();
		List<GrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("Manager"));
		Mockito.doReturn(authorities).when(authorityConverter).convert(record);
		Mockito.doReturn(principal).when(principalProcessor).createPrincipal(Mockito.any(), Mockito.any(),
				Mockito.any());

		UserDetails created = converter(Optional.of(authorityConverter)).convert(record);

		Assertions.assertSame(principal, created);
		Mockito.verify(principalProcessor).createPrincipal("admin", authorities, record);
	}

	/**
	 * The authority converter is optional — a project may resolve roles inside its own {@code PrincipalDataProcessor}
	 * instead. Without it the principal is built with no initial authority rather than with {@code null}, which would
	 * fail inside Spring's {@code User}.
	 */
	@Test
	void fallsBackToAnEmptyAuthorityCollection() {
		PatTokenRecord record = record();
		Mockito.doReturn(principal).when(principalProcessor).createPrincipal(Mockito.any(), Mockito.any(),
				Mockito.any());

		converter(Optional.empty()).convert(record);

		ArgumentCaptor<Collection<? extends GrantedAuthority>> authorities = captor();
		Mockito.verify(principalProcessor).createPrincipal(Mockito.eq("admin"), authorities.capture(),
				Mockito.eq(record));
		Assertions.assertNotNull(authorities.getValue());
		Assertions.assertTrue(authorities.getValue().isEmpty());
	}

	/**
	 * The record travels on as the data payload, so a {@code PrincipalDataProcessor} or {@code PropertyExtractor} of the
	 * application can read the token's own fields — its name, its owner, when it was created.
	 */
	@Test
	void passesTheTokenRecordOnAsTheDataPayload() {
		PatTokenRecord record = record();
		Mockito.doReturn(List.of()).when(authorityConverter).convert(record);
		Mockito.doReturn(principal).when(principalProcessor).createPrincipal(Mockito.any(), Mockito.any(),
				Mockito.any());

		converter(Optional.of(authorityConverter)).convert(record);

		ArgumentCaptor<Object> data = ArgumentCaptor.forClass(Object.class);
		Mockito.verify(principalProcessor).createPrincipal(Mockito.any(), Mockito.any(), data.capture());
		Assertions.assertSame(record, data.getValue());
	}

	private PatPrincipalConverter converter(Optional<PatGrantedAuthorityConverter> authorityConverter) {
		return new PatPrincipalConverter(principalProcessor, authorityConverter);
	}

	@SuppressWarnings("unchecked")
	private static ArgumentCaptor<Collection<? extends GrantedAuthority>> captor() {
		return ArgumentCaptor.forClass(Collection.class);
	}

	private static PatTokenRecord record() {
		return new PatTokenRecord("tokenId", "$2a$10$hash", "admin", "my MCP client",
				Instant.parse("2026-01-01T00:00:00Z"), Instant.parse("2026-01-31T00:00:00Z"));
	}
}
