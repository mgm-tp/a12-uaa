// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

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
