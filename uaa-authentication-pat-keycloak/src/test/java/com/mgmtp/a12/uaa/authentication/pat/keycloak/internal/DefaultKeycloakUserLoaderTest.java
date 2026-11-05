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

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.RealmResource;
import org.keycloak.admin.client.resource.RoleMappingResource;
import org.keycloak.admin.client.resource.RoleScopeResource;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.admin.client.resource.UsersResource;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakPatProperties;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserLoader;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserRecord;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class DefaultKeycloakUserLoaderTest {

	private static final String REALM = "UAARealm";

	@Mock
	private Keycloak keycloak;

	@Mock
	private RealmResource realmResource;

	@Mock
	private UsersResource usersResource;

	@Mock
	private UserResource userResource;

	@Mock
	private RoleMappingResource roleMappingResource;

	@Mock
	private RoleScopeResource roleScopeResource;

	private KeycloakUserLoader loader;

	@BeforeEach
	void setUp() {
		KeycloakPatProperties properties = new KeycloakPatProperties();
		properties.setRealm(REALM);
		Mockito.when(keycloak.realm(REALM)).thenReturn(realmResource);
		Mockito.when(realmResource.users()).thenReturn(usersResource);
		Mockito.when(usersResource.get(Mockito.any())).thenReturn(userResource);
		Mockito.when(userResource.roles()).thenReturn(roleMappingResource);
		Mockito.when(roleMappingResource.realmLevel()).thenReturn(roleScopeResource);
		loader = new DefaultKeycloakUserLoader(keycloak, properties);
	}

	@Test
	void loadsRolesAttributesAndTheEnabledFlag() {
		UserRepresentation representation = representation("admin", true);
		representation.setFirstName("Ada");
		representation.setLastName("Lovelace");
		representation.setEmail("ada@example.org");
		representation.setAttributes(Map.of("nationality", List.of("GB")));
		Mockito.when(usersResource.search("admin", true)).thenReturn(List.of(representation));
		Mockito.when(roleScopeResource.listEffective()).thenReturn(List.of(role("Manager"), role("Reviewer")));

		KeycloakUserRecord record = loader.load("admin");

		Assertions.assertFalse(record.isUnknown());
		Assertions.assertTrue(record.enabled());
		Assertions.assertEquals(List.of("Manager", "Reviewer"), record.roles());
		Assertions.assertEquals("GB", record.firstAttribute("nationality"));
		Assertions.assertEquals("admin", record.firstAttribute("username"));
		Assertions.assertEquals("Ada", record.firstAttribute("firstName"));
		Assertions.assertEquals("Lovelace", record.firstAttribute("lastName"));
		Assertions.assertEquals("ada@example.org", record.firstAttribute("email"));
	}

	@Test
	void carriesTheDisabledFlagOfTheUser() {
		Mockito.when(usersResource.search("admin", true)).thenReturn(List.of(representation("admin", false)));
		Mockito.when(roleScopeResource.listEffective()).thenReturn(List.of(role("Manager")));

		KeycloakUserRecord record = loader.load("admin");

		Assertions.assertFalse(record.enabled());
		Assertions.assertFalse(record.isUnknown(), "a disabled user still exists");
	}

	/**
	 * An unknown user is a normal answer, not a failure: it is cached like any other record, and the two SPI
	 * implementations turn it into no authorities and a rejected authentication respectively.
	 */
	@Test
	void answersUnknownForAUserThatIsNotInTheRealm() {
		Mockito.when(usersResource.search("ghost", true)).thenReturn(List.of());

		KeycloakUserRecord record = loader.load("ghost");

		Assertions.assertSame(KeycloakUserRecord.UNKNOWN, record);
	}

	/**
	 * {@code exact=true} already narrows the search, but a server answering leniently would otherwise hand the roles of
	 * "administrator" to the owner of a token issued for "admin".
	 */
	@Test
	void ignoresAUserWhoseNameOnlyResemblesTheSearchedOne() {
		Mockito.when(usersResource.search("admin", true)).thenReturn(List.of(representation("administrator", true)));

		Assertions.assertSame(KeycloakUserRecord.UNKNOWN, loader.load("admin"));
	}

	private static UserRepresentation representation(String username, boolean enabled) {
		UserRepresentation representation = new UserRepresentation();
		representation.setId("user-" + username);
		representation.setUsername(username);
		representation.setEnabled(enabled);
		return representation;
	}

	private static RoleRepresentation role(String name) {
		RoleRepresentation role = new RoleRepresentation();
		role.setName(name);
		return role;
	}
}
