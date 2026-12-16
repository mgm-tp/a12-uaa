// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.keycloak;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * Snapshot of the Keycloak user data a PAT authentication needs, as returned by {@link KeycloakUserLoader}. Carries no
 * credentials and is serializable, so it survives a distributed cache.
 *
 * @param userId Keycloak user id
 * @param enabled the user's {@code enabled} flag in Keycloak
 * @param roles effective realm role names
 * @param attributes standard and custom attributes, each with its raw multi value list
 */
public record KeycloakUserRecord(String userId, boolean enabled, List<String> roles,
		Map<String, List<String>> attributes) implements Serializable {

	/** Marker for a username that does not exist in Keycloak. */
	public static final KeycloakUserRecord UNKNOWN = new KeycloakUserRecord(null, false, List.of(), Map.of());

	/**
	 * @return {@code true} when the username was not found in Keycloak
	 */
	public boolean isUnknown() {
		return userId == null;
	}

	/**
	 * @param name attribute name
	 * @return the first value of that attribute, or {@code null} when absent
	 */
	public String firstAttribute(String name) {
		List<String> values = attributes.get(name);
		return values == null || values.isEmpty() ? null : values.get(0);
	}
}
