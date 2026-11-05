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
package com.mgmtp.a12.uaa.authentication.pat.keycloak.internal;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakPatProperties;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserLoader;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserRecord;

/**
 * Reads a user's realm roles and attributes from the Keycloak Admin API.
 * <p>
 * Owns the admin client it talks through — built from {@link KeycloakPatProperties} and closed with the application
 * context, since the client holds a connection pool.
 * <p>
 * Attribute names of the standard fields are normalized to {@code firstName}, {@code lastName}, {@code email} and
 * {@code username}, so a {@code PropertyExtractor} sees the same names for a standard field and a custom attribute.
 */
public class DefaultKeycloakUserLoader implements KeycloakUserLoader, AutoCloseable {

	static final String ATTRIBUTE_USERNAME = "username";

	static final String ATTRIBUTE_FIRST_NAME = "firstName";

	static final String ATTRIBUTE_LAST_NAME = "lastName";

	static final String ATTRIBUTE_EMAIL = "email";

	private static final Logger LOGGER = LoggerFactory.getLogger(DefaultKeycloakUserLoader.class);

	private final Keycloak keycloak;

	private final KeycloakPatProperties properties;

	public DefaultKeycloakUserLoader(KeycloakPatProperties properties) {
		this(buildAdminClient(properties), properties);
	}

	DefaultKeycloakUserLoader(Keycloak keycloak, KeycloakPatProperties properties) {
		this.keycloak = keycloak;
		this.properties = properties;
	}

	private static Keycloak buildAdminClient(KeycloakPatProperties properties) {
		LOGGER.info("Building the Keycloak admin client for realm [{}] at [{}]", properties.getRealm(),
				properties.getAuthServerUrl());
		return KeycloakBuilder.builder()
			.serverUrl(properties.getAuthServerUrl())
			.realm(properties.getRealm())
			.clientId(KeycloakPatProperties.ADMIN_CLI_CLIENT_ID)
			.grantType(OAuth2Constants.PASSWORD)
			.username(properties.getUsername())
			.password(properties.getPassword())
			.build();
	}

	@Override
	public void close() {
		keycloak.close();
	}

	@Override
	public KeycloakUserRecord load(String username) {
		RealmResource realm = keycloak.realm(properties.getRealm());
		Optional<UserRepresentation> found = realm.users().search(username, true).stream()
			.filter(user -> username.equalsIgnoreCase(user.getUsername()))
			.findFirst();
		if (found.isEmpty()) {
			LOGGER.warn("User [{}] not found in Keycloak realm [{}]", username, properties.getRealm());
			return KeycloakUserRecord.UNKNOWN;
		}

		UserRepresentation representation = found.get();
		UserResource userResource = realm.users().get(representation.getId());
		List<String> roles = userResource.roles().realmLevel().listEffective().stream()
			.map(RoleRepresentation::getName)
			.toList();

		LOGGER.debug("Loaded Keycloak user [{}] with {} effective realm roles", username, roles.size());
		return new KeycloakUserRecord(representation.getId(), Boolean.TRUE.equals(representation.isEnabled()), roles,
				collectAttributes(representation));
	}

	private Map<String, List<String>> collectAttributes(UserRepresentation representation) {
		Map<String, List<String>> attributes = new HashMap<>();
		Optional.ofNullable(representation.getAttributes()).ifPresent(attributes::putAll);
		putIfPresent(attributes, ATTRIBUTE_USERNAME, representation.getUsername());
		putIfPresent(attributes, ATTRIBUTE_FIRST_NAME, representation.getFirstName());
		putIfPresent(attributes, ATTRIBUTE_LAST_NAME, representation.getLastName());
		putIfPresent(attributes, ATTRIBUTE_EMAIL, representation.getEmail());
		return Collections.unmodifiableMap(attributes);
	}

	private void putIfPresent(Map<String, List<String>> attributes, String name, String value) {
		if (value != null) {
			attributes.put(name, new ArrayList<>(List.of(value)));
		}
	}
}
