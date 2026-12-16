// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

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
