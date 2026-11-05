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

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Configuration of the Keycloak-backed PAT principal construction.
 * <p>
 * No client id or secret is needed: the Admin API is called through Keycloak's built-in public {@code admin-cli} client.
 * Configure the credentials of a Keycloak user holding the read-only {@code view-users} and {@code view-realm} roles of
 * the {@code realm-management} client.
 */
@ConfigurationProperties(prefix = KeycloakPatProperties.PREFIX)
public class KeycloakPatProperties {

	public static final String PREFIX = "mgmtp.a12.uaa.authentication.pat.keycloak";

	/** Built-in Keycloak client used for the Admin API — public, so no secret is involved. */
	public static final String ADMIN_CLI_CLIENT_ID = "admin-cli";

	private String authServerUrl = "http://localhost:9090";

	private String realm;

	private String username;

	private String password;

	private String userRecordCacheName = "keycloakUserRecordCache";

	private String authorityPrefix = "";

	public String getAuthServerUrl() {
		return authServerUrl;
	}

	public void setAuthServerUrl(String authServerUrl) {
		this.authServerUrl = authServerUrl;
	}

	public String getRealm() {
		return realm;
	}

	public void setRealm(String realm) {
		this.realm = realm;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	/**
	 * @return name of the cache holding username to Keycloak user data. Optional — without a cache of that name every
	 *         request queries the Admin API. The application registers it in its own cache manager and owns its TTL,
	 *         which is what decides how fast a role change in Keycloak takes effect.
	 */
	public String getUserRecordCacheName() {
		return userRecordCacheName;
	}

	public void setUserRecordCacheName(String userRecordCacheName) {
		this.userRecordCacheName = userRecordCacheName;
	}

	/**
	 * @return prefix prepended to every mapped authority, empty by default so role names reach the authorization
	 *         definitions unchanged
	 */
	public String getAuthorityPrefix() {
		return authorityPrefix;
	}

	public void setAuthorityPrefix(String authorityPrefix) {
		this.authorityPrefix = authorityPrefix;
	}
}
