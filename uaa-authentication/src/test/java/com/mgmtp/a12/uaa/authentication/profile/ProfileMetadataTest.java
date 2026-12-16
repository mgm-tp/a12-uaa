// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.profile;

import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.BindException;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.profile.ProfileMetadata.EditMode;
import com.mgmtp.a12.uaa.authentication.profile.ProfileMetadata.ProviderName;

import tools.jackson.databind.json.JsonMapper;

public class ProfileMetadataTest {

	private static final String PREFIX = "mgmtp.a12.uaa.authentication.profile";

	private static ProfileMetadata bind(Map<String, String> properties) {
		return new Binder(new MapConfigurationPropertySource(properties)).bindOrCreate(PREFIX, ProfileMetadata.class);
	}

	@Test
	public void bind_shouldUseTheDefaults_whenNothingIsConfigured() {
		ProfileMetadata metadata = bind(Map.of());

		Assertions.assertEquals(Map.of(
			AuthenticationType.LOCAL, EditMode.READ_ONLY,
			AuthenticationType.ACTIVE_DIRECTORY_LDAP, EditMode.READ_ONLY,
			AuthenticationType.OAUTH2, EditMode.DEEP_LINK,
			AuthenticationType.SAML, EditMode.DEEP_LINK), metadata.getEditMode());
		Assertions.assertEquals(ProviderName.KEYCLOAK, metadata.getProvider().getName());
		Assertions.assertEquals(Map.of(), metadata.getProvider().getActionUrls(), "no action URL by default");
		Assertions.assertNull(metadata.getProvider().getOpenInNewTab(), "the client decides per provider");
	}

	@Test
	public void copy_shouldKeepAMissingProvider() {
		ProfileMetadata configured = new ProfileMetadata();
		configured.setProvider(null);

		Assertions.assertNull(new ProfileMetadata(configured).getProvider());
	}

	@Test
	public void bind_shouldOverrideSingleDefaults_andKeepTheOthers() {
		ProfileMetadata metadata = bind(Map.of(
			PREFIX + ".edit-mode.LOCAL", "in-app",
			PREFIX + ".provider.name", "link",
			PREFIX + ".provider.action-urls.CONFIGURE_TOTP", "https://idp.example.com/totp",
			PREFIX + ".provider.open-in-new-tab", "false"));

		Assertions.assertEquals(Map.of(
			AuthenticationType.LOCAL, EditMode.IN_APP,
			AuthenticationType.ACTIVE_DIRECTORY_LDAP, EditMode.READ_ONLY,
			AuthenticationType.OAUTH2, EditMode.DEEP_LINK,
			AuthenticationType.SAML, EditMode.DEEP_LINK), metadata.getEditMode());
		Assertions.assertEquals(ProviderName.LINK, metadata.getProvider().getName());
		Assertions.assertEquals(Map.of("CONFIGURE_TOTP", "https://idp.example.com/totp"), metadata.getProvider().getActionUrls());
		Assertions.assertEquals(Boolean.FALSE, metadata.getProvider().getOpenInNewTab());
	}

	@Test
	public void bind_shouldFail_whenTheEditModeIsUnknown() {
		Assertions.assertThrows(BindException.class, () -> bind(Map.of(PREFIX + ".edit-mode.LOCAL", "inline")));
	}

	@Test
	public void bind_shouldFail_whenTheAuthenticationTypeIsUnknown() {
		Assertions.assertThrows(BindException.class, () -> bind(Map.of(PREFIX + ".edit-mode.LOKAL", "in-app")));
	}

	@Test
	public void bind_shouldFail_whenTheProviderIsUnknown() {
		Assertions.assertThrows(BindException.class, () -> bind(Map.of(PREFIX + ".provider.name", "okta")));
	}

	@Test
	public void serialize_shouldWriteTheClientNames_andLeaveUnsetValuesOut() {
		ProfileMetadata metadata = new ProfileMetadata();
		metadata.getEditMode().clear();
		metadata.getEditMode().put(AuthenticationType.OAUTH2, EditMode.DEEP_LINK);
		ProfileMetadata.Entry hidden = new ProfileMetadata.Entry();
		hidden.setVisible(false);
		metadata.getSections().put("password", hidden);

		// a plain mapper, not the NON_NULL one of SerializationUtils, so the class itself must leave the nulls out
		String json = JsonMapper.builder().build().writeValueAsString(metadata);

		Assertions.assertEquals("{\"editMode\":{\"OAUTH2\":\"deep-link\"},\"fields\":{},\"provider\":{\"actionUrls\":{},\"name\":\"keycloak\"},"
			+ "\"sections\":{\"password\":{\"visible\":false}},\"tabs\":{}}", json);
	}
}
