// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.web.internal;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.config.client.ClientSelfconfiguration;
import com.mgmtp.a12.uaa.authentication.config.client.properties.ClientProperties;
import com.mgmtp.a12.uaa.authentication.config.client.properties.OidcProperties;
import com.mgmtp.a12.uaa.authentication.config.client.properties.SamlProperties;
import com.mgmtp.a12.uaa.authentication.config.client.properties.SsoProperties;
import com.mgmtp.a12.uaa.authentication.config.common.UrlProperty;
import com.mgmtp.a12.uaa.authentication.junit.SerializationUtils;
import com.mgmtp.a12.uaa.authentication.profile.ProfileMetadata;
import com.mgmtp.a12.uaa.authentication.profile.ProfileMetadata.EditMode;
import com.mgmtp.a12.uaa.authentication.profile.ProfileMetadata.ProviderName;
import com.mgmtp.a12.uaa.authentication.profile.UserProfile;
import com.mgmtp.a12.uaa.authentication.profile.UserProfileCustomizer;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class AuthenticationControllerTest {

	private static final String TOKEN_KEY = "access_token";
	private static final String TOKEN_RENEW_IN_SECONDS = "token_renew_in_seconds";
	public static final String APPLICATION_BASE_URL = "application_base_url";
	public static final String UAA_BASE_URL = "uaa_base_url";
	public static final String AUTHORIZATION_DATA_STORE = "authorization_data_store";
	public static final String CONTEXT_1 = "context1";
	public static final String CONTEXT_2 = "context2";
	public static final String LOGIN_URL = "login_url";
	public static final String USERNAME_XPATH = "username_xpath";
	public static final String PASSWORD_XPATH = "password_xpath";
	public static final String LOGIN_BUTTON_XPATH = "login_button_xpath";

	@InjectMocks
	private final AuthenticationController authenticationController = new AuthenticationController();

	@Mock
	private AuthenticationProperties authenticationProperties;

	@Mock
	private ObjectProvider<UserProfileCustomizer> userProfileCustomizers;

	@BeforeEach
	public void init() {
		// the security context is per thread, and a test class that ran before on this thread may have left a user in it
		SecurityContextHolder.clearContext();
		AuthenticationProperties.Cors cors = new AuthenticationProperties.Cors();
		cors.setExposedHeaders(List.of(TOKEN_KEY));
		cors.setExposedHeaders(List.of(TOKEN_RENEW_IN_SECONDS));
		Mockito.when(authenticationProperties.getCors()).thenReturn(cors);
	}

	@Test
	public void selfConfigurationSuccess_shouldReturnClientSelfconfiguration_whenGivenAuthTypeOauth2WithLogoutIdpFalse() throws IOException {

		ClientProperties clientProperties = mockCommonClientSelfconfiguration();
		OidcProperties oidcProperties = new OidcProperties();
		oidcProperties.getIdpLogout().setEnabled(false);
		clientProperties.setOidc(oidcProperties);

		Mockito.when(authenticationProperties.getTypes()).thenReturn(List.of(AuthenticationType.OAUTH2));
		Mockito.when(authenticationProperties.getClientSelfconfiguration()).thenReturn(clientProperties);

		ClientSelfconfiguration clientSelfconfiguration = authenticationController.selfConfiguration();
		SerializationUtils.assertSerialization("/selfconfiguration/oauth2_logout_idp_false.json", clientSelfconfiguration);
	}

	@Test
	public void selfConfigurationSuccess_shouldReturnClientSelfconfiguration_whenGivenAuthTypeOauth2WithLogoutIdpTrue() throws IOException {
		ClientProperties clientProperties = mockCommonClientSelfconfiguration();
		OidcProperties oidcProperties = new OidcProperties();
		oidcProperties.getIdpLogout().setEnabled(true);
		clientProperties.setOidc(oidcProperties);

		Mockito.when(authenticationProperties.getTypes()).thenReturn(List.of(AuthenticationType.OAUTH2));
		Mockito.when(authenticationProperties.getClientSelfconfiguration()).thenReturn(clientProperties);

		ClientSelfconfiguration clientSelfconfiguration = authenticationController.selfConfiguration();
		SerializationUtils.assertSerialization("/selfconfiguration/oauth2_logout_idp_true.json", clientSelfconfiguration);
	}

	@Test
	public void selfConfigurationSuccess_shouldReturnClientSelfconfiguration_whenGivenAuthTypeOauth2WithDefaultLogoutIdp() throws IOException {
		ClientProperties clientProperties = mockCommonClientSelfconfiguration();
		OidcProperties oidcProperties = new OidcProperties();
		clientProperties.setOidc(oidcProperties);

		Mockito.when(authenticationProperties.getTypes()).thenReturn(List.of(AuthenticationType.OAUTH2));
		Mockito.when(authenticationProperties.getClientSelfconfiguration()).thenReturn(clientProperties);

		ClientSelfconfiguration clientSelfconfiguration = authenticationController.selfConfiguration();
		SerializationUtils.assertSerialization("/selfconfiguration/oauth2_logout_idp_true.json", clientSelfconfiguration);
	}

	@Test
	public void selfConfigurationSuccess_shouldReturnClientSelfconfiguration_whenGivenAuthTypeLocal() throws IOException {
		ClientProperties clientProperties = mockCommonClientSelfconfiguration();

		Mockito.when(authenticationProperties.getTypes()).thenReturn(List.of(AuthenticationType.LOCAL));
		Mockito.when(authenticationProperties.getClientSelfconfiguration()).thenReturn(clientProperties);

		ClientSelfconfiguration clientSelfconfiguration = authenticationController.selfConfiguration();
		SerializationUtils.assertSerialization("/selfconfiguration/local.json", clientSelfconfiguration);
	}

	@Test
	public void selfConfigurationSuccess_shouldReturnClientSelfconfiguration_whenGivenAuthTypeSaml() throws IOException {
		ClientProperties clientProperties = mockCommonClientSelfconfiguration();
		SamlProperties samlProperties = new SamlProperties();
		samlProperties.setLoginRelative(new UrlProperty(LOGIN_URL));
		SsoProperties ssoProperties = new SsoProperties();
		samlProperties.setSsoConfiguration(ssoProperties);
		ssoProperties.setUsernameXpath(USERNAME_XPATH);
		ssoProperties.setPasswordXpath(PASSWORD_XPATH);
		ssoProperties.setLoginButtonXpath(LOGIN_BUTTON_XPATH);
		clientProperties.setSaml(samlProperties);

		Mockito.when(authenticationProperties.getTypes()).thenReturn(List.of(AuthenticationType.SAML));
		Mockito.when(authenticationProperties.getClientSelfconfiguration()).thenReturn(clientProperties);

		ClientSelfconfiguration clientSelfconfiguration = authenticationController.selfConfiguration();
		SerializationUtils.assertSerialization("/selfconfiguration/saml.json", clientSelfconfiguration);
	}

	@Test
	public void selfConfigurationSuccess_shouldReturnClientSelfconfiguration_whenGivenAuthTypeLdap() throws IOException {
		ClientProperties clientProperties = mockCommonClientSelfconfiguration();

		Mockito.when(authenticationProperties.getTypes()).thenReturn(List.of(AuthenticationType.ACTIVE_DIRECTORY_LDAP));
		Mockito.when(authenticationProperties.getClientSelfconfiguration()).thenReturn(clientProperties);

		ClientSelfconfiguration clientSelfconfiguration = authenticationController.selfConfiguration();
		SerializationUtils.assertSerialization("/selfconfiguration/ldap.json", clientSelfconfiguration);
	}

	@AfterEach
	public void clearSecurityContext() {
		SecurityContextHolder.clearContext();
	}

	@Test
	public void userProfile_shouldReturnCurrentUserWithConfiguredMetadata_andApplyCustomizersInOrder() {
		ProfileMetadata configured = new ProfileMetadata();
		configured.getEditMode().put(AuthenticationType.LOCAL, EditMode.IN_APP);
		configured.getProvider().setName(ProviderName.LINK);
		Mockito.when(authenticationProperties.getProfile()).thenReturn(configured);
		SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("jnovak", "secret"));

		UserProfileCustomizer ownUser = profile -> profile.setUser(Map.of("username", "jnovak", "additionalProperties", Map.of("team", "Claims")));
		UserProfileCustomizer readOnlyForAll = profile -> {
			Assertions.assertInstanceOf(Map.class, profile.getUser(), "customizers see the changes of the ones before");
			profile.getMetadata().getEditMode().put(AuthenticationType.LOCAL, EditMode.READ_ONLY);
		};
		Mockito.when(userProfileCustomizers.orderedStream()).thenReturn(Stream.of(ownUser, readOnlyForAll));

		UserProfile profile = authenticationController.userProfile();

		Assertions.assertEquals(Map.of("username", "jnovak", "additionalProperties", Map.of("team", "Claims")), profile.getUser());
		Assertions.assertEquals(EditMode.READ_ONLY, profile.getMetadata().getEditMode().get(AuthenticationType.LOCAL));
		Assertions.assertEquals(ProviderName.LINK, profile.getMetadata().getProvider().getName());
		Assertions.assertEquals(EditMode.IN_APP, configured.getEditMode().get(AuthenticationType.LOCAL), "the configured defaults stay untouched");
	}

	@Test
	public void userProfile_shouldSendTheConfiguredActionUrlsOnly() {
		SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken("jnovak", "secret"));
		Mockito.when(userProfileCustomizers.orderedStream()).thenAnswer(invocation -> Stream.empty());

		Assertions.assertEquals(Map.of(), providerSentFor(new ProfileMetadata()).getActionUrls(), "no action URL by default");

		ProfileMetadata link = new ProfileMetadata();
		link.getProvider().setName(ProviderName.LINK);
		Assertions.assertEquals(Map.of(), providerSentFor(link).getActionUrls());

		ProfileMetadata own = new ProfileMetadata();
		own.getProvider().getActionUrls().put("CONFIGURE_TOTP", "https://kc.example.com/totp");
		Assertions.assertEquals(Map.of("CONFIGURE_TOTP", "https://kc.example.com/totp"), providerSentFor(own).getActionUrls());

		ProfileMetadata noProvider = new ProfileMetadata();
		noProvider.setProvider(null);
		Assertions.assertNull(providerSentFor(noProvider));
	}

	private ProfileMetadata.Provider providerSentFor(ProfileMetadata configured) {
		Mockito.when(authenticationProperties.getProfile()).thenReturn(configured);
		return authenticationController.userProfile().getMetadata().getProvider();
	}

	@Test
	public void userProfile_shouldFail_whenNoUserIsAuthenticated() {
		Assertions.assertThrows(IllegalStateException.class, () -> authenticationController.userProfile());
	}

	private static ClientProperties mockCommonClientSelfconfiguration() {
		ClientProperties clientProperties = new ClientProperties();
		clientProperties.setApplicationBase(new UrlProperty(APPLICATION_BASE_URL));
		clientProperties.setUaaBase(new UrlProperty(UAA_BASE_URL));
		clientProperties.setAuthorizationDataStore(AUTHORIZATION_DATA_STORE);
		clientProperties.setExcludedDelegatedContexts(new String[] { CONTEXT_1, CONTEXT_2 });
		return clientProperties;
	}

}
