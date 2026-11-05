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

/**
 * Switch deciding where the example resolves the roles and attributes of a PAT-authenticated user from.
 * <p>
 * A personal access token stores nothing but its owner's username, so every request has to look the user up somewhere.
 * The example demonstrates both answers:
 * <ul>
 * <li>{@code false} (default, profile {@code pat}) — the local user store of this application, through
 * {@link LocalUserPatGrantedAuthorityConverter} and
 * {@link com.mgmtp.a12.uaa.example.authentication.pat.principal_extension.PatPropertyExtractor}.</li>
 * <li>{@code true} (profile {@code pat_keycloak}) — the Keycloak realm, through {@code uaa-authentication-pat-keycloak},
 * whose auto-configuration activates in that profile because it also sets
 * {@code mgmtp.a12.uaa.authentication.pat.keycloak.auth-server-url}.</li>
 * </ul>
 * This is an example-only property; UAA itself has no such switch, since a real application resolves principals from
 * exactly one place.
 */
public final class PatPrincipalSource {

	/** Name of the switch; {@code false} unless the {@code pat_keycloak} profile is active. */
	public static final String KEYCLOAK_PRINCIPALS_PROPERTY = "uaa.example.pat.keycloak-principals";

	private PatPrincipalSource() {
	}
}
