// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.profile;

import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonValue;
import com.mgmtp.a12.uaa.authentication.AuthenticationType;

/**
 * How {@code uaa-profile-client} presents the profile, sent as {@code metadata} of the {@code userProfile} endpoint. The
 * defaults come from {@code mgmtp.a12.uaa.authentication.profile.*}; a {@link UserProfileCustomizer} may change them per
 * request. The project's client configuration wins over these values. Unknown authentication types, edit modes or
 * provider names fail the startup; unset values are left out of the response.
 * <p>
 * Defaults: {@code info} is read-only on LOCAL and ACTIVE_DIRECTORY_LDAP and links to the identity provider on OAUTH2
 * and SAML; the provider is {@code keycloak}, without action URLs. A property overrides a single value, e.g.
 * {@code edit-mode.LOCAL} leaves the other authentication types as they are; the pages of the identity provider are
 * set with {@code provider.action-urls.*}.
 *
 * <pre>
 * mgmtp.a12.uaa.authentication.profile.edit-mode.LOCAL=in-app
 * mgmtp.a12.uaa.authentication.profile.provider.name=link
 * mgmtp.a12.uaa.authentication.profile.provider.action-urls.UPDATE_PROFILE=https://idp.example.com/account
 * mgmtp.a12.uaa.authentication.profile.provider.action-urls.UPDATE_PASSWORD=https://idp.example.com/password
 * mgmtp.a12.uaa.authentication.profile.provider.open-in-new-tab=false
 * mgmtp.a12.uaa.authentication.profile.sections.password.visible=false
 * mgmtp.a12.uaa.authentication.profile.fields.email.order=150
 * </pre>
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProfileMetadata {

	private Map<AuthenticationType, EditMode> editMode = defaultEditMode();
	private Provider provider = new Provider();
	private Map<String, Entry> tabs = new LinkedHashMap<>();
	private Map<String, Entry> sections = new LinkedHashMap<>();
	private Map<String, Entry> fields = new LinkedHashMap<>();

	public ProfileMetadata() {
	}

	/**
	 * Deep copy, so a customizer can change the metadata of one request without touching the configured defaults.
	 */
	public ProfileMetadata(ProfileMetadata source) {
		editMode = new LinkedHashMap<>(source.editMode);
		provider = source.provider == null ? null : new Provider(source.provider);
		tabs = copy(source.tabs);
		sections = copy(source.sections);
		fields = copy(source.fields);
	}

	private static Map<AuthenticationType, EditMode> defaultEditMode() {
		Map<AuthenticationType, EditMode> result = new LinkedHashMap<>();
		result.put(AuthenticationType.LOCAL, EditMode.READ_ONLY);
		result.put(AuthenticationType.ACTIVE_DIRECTORY_LDAP, EditMode.READ_ONLY);
		result.put(AuthenticationType.OAUTH2, EditMode.DEEP_LINK);
		result.put(AuthenticationType.SAML, EditMode.DEEP_LINK);
		return result;
	}

	private static Map<String, Entry> copy(Map<String, Entry> entries) {
		Map<String, Entry> result = new LinkedHashMap<>();
		entries.forEach((id, entry) -> result.put(id, new Entry(entry)));
		return result;
	}

	/**
	 * @return edit mode of the built-in {@code info} section per authentication type, e.g. {@code LOCAL -> in-app}.
	 *         Defaults to read-only on LOCAL and ACTIVE_DIRECTORY_LDAP and deep-link on OAUTH2 and SAML; authentication
	 *         types left out are read-only.
	 */
	public Map<AuthenticationType, EditMode> getEditMode() {
		return editMode;
	}

	public void setEditMode(Map<AuthenticationType, EditMode> editMode) {
		this.editMode = editMode;
	}

	/**
	 * @return the identity provider the profile links to
	 */
	public Provider getProvider() {
		return provider;
	}

	public void setProvider(Provider provider) {
		this.provider = provider;
	}

	/**
	 * @return order or visibility per existing tab id
	 */
	public Map<String, Entry> getTabs() {
		return tabs;
	}

	public void setTabs(Map<String, Entry> tabs) {
		this.tabs = tabs;
	}

	/**
	 * @return order or visibility per existing section id
	 */
	public Map<String, Entry> getSections() {
		return sections;
	}

	public void setSections(Map<String, Entry> sections) {
		this.sections = sections;
	}

	/**
	 * @return order or visibility per existing field key
	 */
	public Map<String, Entry> getFields() {
		return fields;
	}

	public void setFields(Map<String, Entry> fields) {
		this.fields = fields;
	}

	@Override
	public String toString() {
		return "ProfileMetadata{editMode=" + editMode + ", provider=" + provider + ", tabs=" + tabs + ", sections=" + sections
			+ ", fields=" + fields + '}';
	}

	/**
	 * How a section of the profile is edited, written as {@code in-app}, {@code deep-link} or {@code read-only}.
	 */
	public enum EditMode {

		/** Edited in the profile itself. */
		IN_APP("in-app"),
		/** Read-only, with a link to the account page of the identity provider. */
		DEEP_LINK("deep-link"),
		/** Display only. */
		READ_ONLY("read-only");

		private final String value;

		EditMode(String value) {
			this.value = value;
		}

		/**
		 * @return the name the client uses, e.g. {@code in-app}
		 */
		@JsonValue
		public String getValue() {
			return value;
		}
	}

	/**
	 * The built-in identity provider adapters of the client, written as {@code keycloak}, {@code link} or {@code none}.
	 */
	public enum ProviderName {

		/** Keycloak: account page and actions derived from the OIDC settings. */
		KEYCLOAK("keycloak"),
		/** Plain links to the configured account and action URLs. */
		LINK("link"),
		/** No identity provider: no account link, no actions. */
		NONE("none");

		private final String value;

		ProviderName(String value) {
			this.value = value;
		}

		/**
		 * @return the name the client uses, e.g. {@code keycloak}
		 */
		@JsonValue
		public String getValue() {
			return value;
		}
	}

	@JsonInclude(JsonInclude.Include.NON_NULL)
	public static class Provider {

		private ProviderName name = ProviderName.KEYCLOAK;
		private Map<String, String> actionUrls = new LinkedHashMap<>();
		private Boolean openInNewTab;

		public Provider() {
		}

		public Provider(Provider source) {
			name = source.name;
			actionUrls = source.actionUrls == null ? null : new LinkedHashMap<>(source.actionUrls);
			openInNewTab = source.openInNewTab;
		}

		/**
		 * @return the provider adapter, defaults to {@code keycloak}
		 */
		public ProviderName getName() {
			return name;
		}

		public void setName(ProviderName name) {
			this.name = name;
		}

		/**
		 * @return IDP page per action name, e.g. {@code UPDATE_PROFILE} for the account page or {@code UPDATE_PASSWORD};
		 *         {@code {returnUrl}} is replaced with the current page. Used by the {@code link} provider, and by
		 *         {@code keycloak} outside an OAUTH2 login or with {@link #getOpenInNewTab() openInNewTab}; there an unset
		 *         {@code UPDATE_PROFILE} is the account console derived from the OIDC settings. Empty by default: an
		 *         action without a page is not supported there, and its {@code deep-link} section is read-only.
		 */
		public Map<String, String> getActionUrls() {
			return actionUrls;
		}

		public void setActionUrls(Map<String, String> actionUrls) {
			this.actionUrls = actionUrls;
		}

		/**
		 * @return whether the action pages open in a new tab; unset is {@code false}, the current tab. A new tab means the
		 *         current page has no way to know the result. On an OAUTH2 login, {@code keycloak} runs an action as
		 *         Keycloak action in the current tab, which returns its result; with {@code true} it opens the action's page
		 *         in a new tab instead, when there is one.
		 */
		public Boolean getOpenInNewTab() {
			return openInNewTab;
		}

		public void setOpenInNewTab(Boolean openInNewTab) {
			this.openInNewTab = openInNewTab;
		}

		@Override
		public String toString() {
			return "Provider{name=" + name + ", actionUrls=" + actionUrls + ", openInNewTab=" + openInNewTab + '}';
		}
	}

	@JsonInclude(JsonInclude.Include.NON_NULL)
	public static class Entry {

		private Boolean visible;
		private Integer order;

		public Entry() {
		}

		public Entry(Entry source) {
			visible = source.visible;
			order = source.order;
		}

		/**
		 * @return {@code false} hides the entry, unless the client configuration shows it explicitly
		 */
		public Boolean getVisible() {
			return visible;
		}

		public void setVisible(Boolean visible) {
			this.visible = visible;
		}

		/**
		 * @return position among its siblings; the built-ins use 100, 200, ...
		 */
		public Integer getOrder() {
			return order;
		}

		public void setOrder(Integer order) {
			this.order = order;
		}

		@Override
		public String toString() {
			return "Entry{visible=" + visible + ", order=" + order + '}';
		}
	}
}
