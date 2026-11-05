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
package com.mgmtp.a12.uaa.authentication.pat.keycloak;

/**
 * Loads the Keycloak user data a personal access token authentication needs: the {@code enabled} flag, the effective
 * realm roles and the user attributes.
 * <p>
 * The shipped implementation reads them through the Keycloak Admin API. Declaring a bean of this type replaces it — for
 * a realm that is only reachable through a gateway, an own user service, or a local mirror of the realm.
 * <p>
 * An implementation must not throw for an unknown user; it returns {@link KeycloakUserRecord#UNKNOWN} instead, which
 * ends in a rejected authentication. It must be thread-safe, and it is called at most once per username per request
 * while a cache is configured, on every lookup otherwise.
 */
public interface KeycloakUserLoader {

	/**
	 * @param username the username carried by the token record
	 * @return the snapshot of that user, or {@link KeycloakUserRecord#UNKNOWN} when the username is unknown
	 */
	KeycloakUserRecord load(String username);
}
