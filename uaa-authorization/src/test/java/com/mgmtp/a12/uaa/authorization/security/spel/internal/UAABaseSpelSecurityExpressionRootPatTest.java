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
package com.mgmtp.a12.uaa.authorization.security.spel.internal;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import com.mgmtp.a12.uaa.authentication.pat.PatAuthentication;

/**
 * {@code isNotPatAuthenticated()} is the guard an authorization definition uses to keep an operation out of reach of a
 * personal access token. It compares the simple class name as a string, because {@code uaa-authorization} does not depend
 * on {@code uaa-authentication} — so a rename of {@code PatAuthentication} would silently turn the guard into a
 * permanent {@code true} and let every token through. These tests are the only thing that turns such a rename into a
 * failing build.
 */
class UAABaseSpelSecurityExpressionRootPatTest {

	@Test
	void theClassNameTheGuardMatchesOnStillExists() {
		Assertions.assertEquals("PatAuthentication", PatAuthentication.class.getSimpleName(),
				"UAABaseSpelSecurityExpressionRoot.isNotPatAuthenticated() matches this name as a literal string");
	}

	@Test
	void answersFalseForAPatAuthentication() {
		Authentication authentication = new PatAuthentication("tokenId",
				new User("admin", "", List.of(new SimpleGrantedAuthority("Manager"))),
				List.of(new SimpleGrantedAuthority("Manager")));

		Assertions.assertFalse(new UAABaseSpelSecurityExpressionRoot(authentication).isNotPatAuthenticated());
	}

	@Test
	void answersTrueForAnInteractiveAuthentication() {
		Authentication authentication = UsernamePasswordAuthenticationToken.authenticated("admin", "",
				List.of(new SimpleGrantedAuthority("Manager")));

		Assertions.assertTrue(new UAABaseSpelSecurityExpressionRoot(authentication).isNotPatAuthenticated());
	}
}
