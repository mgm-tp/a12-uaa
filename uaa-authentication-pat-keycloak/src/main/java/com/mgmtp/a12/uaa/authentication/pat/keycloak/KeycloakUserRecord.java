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
