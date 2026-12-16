// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.keycloak.internal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserLoader;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserRecord;
import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PropertyExtractor;

/**
 * Supplies additional principal properties for PAT authentication from the Keycloak user attributes. Which properties
 * are wanted is decided by {@code principal.additional-properties}.
 */
public class KeycloakPatPropertyExtractor implements PropertyExtractor<PatTokenRecord> {

	private static final Logger LOGGER = LoggerFactory.getLogger(KeycloakPatPropertyExtractor.class);

	private final KeycloakUserRecordCache userRecordCache;

	private final KeycloakUserLoader userLoader;

	public KeycloakPatPropertyExtractor(KeycloakUserRecordCache userRecordCache, KeycloakUserLoader userLoader) {
		this.userRecordCache = userRecordCache;
		this.userLoader = userLoader;
	}

	@Override
	public String extractProperty(AbstractExtendedPrincipal<?> user, PatTokenRecord payload, String propertyName) {
		KeycloakUserRecord keycloakUser = userRecordCache.get(payload.getUsername(), userLoader);
		if (keycloakUser.isUnknown()) {
			return null;
		}
		String value = keycloakUser.firstAttribute(propertyName);
		if (value == null) {
			LOGGER.debug("Keycloak user [{}] has no attribute [{}]", payload.getUsername(), propertyName);
		}
		return value;
	}
}
