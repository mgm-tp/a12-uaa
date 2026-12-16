// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest;

import java.util.concurrent.ScheduledFuture;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.core.io.DefaultResourceLoader;
import org.springframework.core.io.Resource;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.test.util.ReflectionTestUtils;

import com.mgmtp.a12.connector.rest.AcceptHeaderInterceptor;
import com.mgmtp.a12.uaa.client.rest.auth.AuthenticationHandler;
import com.mgmtp.a12.uaa.client.rest.auth.TokenAcquirer;
import com.mgmtp.a12.uaa.client.rest.auth.TokenRefresher;
import com.mgmtp.a12.uaa.client.rest.auth.TokenValidator;
import com.mgmtp.a12.uaa.client.rest.auth.internal.AuthorizationInterceptor;
import com.mgmtp.a12.uaa.client.rest.auth.internal.DelegatedAuthenticationHandler;
import com.mgmtp.a12.uaa.client.rest.auth.internal.SingleThreadAuthenticationHandler;
import com.mgmtp.a12.uaa.client.rest.auth.internal.store.AtomicAuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.RefreshTokenScheduler;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.UAACertificateTokenAcquirer;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.jwt.LoginEndpointTokenAcquirer;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.jwt.UAAJwtSamlTokenAcquirer;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.oauth2.ClientType;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.oauth2.UAAOauth2ConfidentialTokenAcquirer;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.oauth2.UAAOauth2PublicTokenAcquirer;
import com.mgmtp.a12.uaa.client.rest.cache.CacheNameMapper;
import com.mgmtp.a12.uaa.client.rest.config.AuthenticationType;
import com.mgmtp.a12.uaa.client.rest.config.common.UrlProperty;
import com.mgmtp.a12.uaa.client.rest.config.properties.OidcProperties;
import com.mgmtp.a12.uaa.client.rest.config.properties.SsoProperties;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientAuthenticationProperties;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class UAARestClientInterceptorFactoryTest {

	private UAARestClientProperties uaaRestClientProperties;
	@Mock
	private TokenValidator tokenValidator;

	@BeforeEach
	void setUp() {
		uaaRestClientProperties = new UAARestClientProperties();
		uaaRestClientProperties.setUaaBase(new UrlProperty("http://localhost:8080"));
		uaaRestClientProperties.setAuthorizationHeaderName("Authorization");
		uaaRestClientProperties.setGeneratedTokenHeaderName("access_token");
		uaaRestClientProperties.setGeneratedTokenRenewInSecondsHeaderName("token_renew_in_seconds");
		UAARestClientAuthenticationProperties authConfiguration = new UAARestClientAuthenticationProperties();
		authConfiguration.setUsername("admin");
		authConfiguration.setPassword("admin");
		uaaRestClientProperties.setAuthenticationConfiguration(authConfiguration);

		Mockito.when(tokenValidator.isTokenValid(Mockito.anyString())).thenReturn(true);
	}

	// Every client owns its scheduler, closing one must not stop the token renewal of another one.
	@Test
	void everyClientOwnsItsSchedulerAndClosingOneDoesNotAffectAnother() {
		uaaRestClientProperties.setAuthenticationType(AuthenticationType.LOCAL);

		UAARestClientAuthorizationConfig closedConfig =
			UAARestClientInterceptorFactory.createAuthorizationInterceptorWithCaching(uaaRestClientProperties, null, new CacheNameMapper[] {});
		UAARestClientAuthorizationConfig survivingConfig =
			UAARestClientInterceptorFactory.createAuthorizationInterceptorWithCaching(uaaRestClientProperties, null, new CacheNameMapper[] {});

		RefreshTokenScheduler closedScheduler = (RefreshTokenScheduler) ReflectionTestUtils.getField(closedConfig, "refreshTokenScheduler");
		RefreshTokenScheduler survivingScheduler = (RefreshTokenScheduler) ReflectionTestUtils.getField(survivingConfig, "refreshTokenScheduler");
		Assertions.assertNotSame(closedScheduler, survivingScheduler);

		closedConfig.close();

		ScheduledFuture<?> schedule =
			survivingScheduler.scheduleTokenRenewal(Mockito.mock(TokenRefresher.class), new AtomicAuthorizationDataStore(), 50, 2);
		Assertions.assertNotNull(schedule);
		Assertions.assertFalse(schedule.isCancelled());

		survivingConfig.close();
	}

	@Test
	void createAuthorizationInterceptorTestDELEGATED() {
		uaaRestClientProperties.setAuthenticationType(AuthenticationType.DELEGATED);

		ClientHttpRequestInterceptor clientHttpRequestInterceptor = UAARestClientInterceptorFactory.createAuthorizationInterceptor(uaaRestClientProperties);
		Assertions.assertEquals(AuthorizationInterceptor.class, clientHttpRequestInterceptor.getClass());

		AuthorizationInterceptor authorizationInterceptor = (AuthorizationInterceptor) clientHttpRequestInterceptor;
		AuthenticationHandler authHandler = (AuthenticationHandler) ReflectionTestUtils.getField(authorizationInterceptor, "authenticationHandler");
		Assertions.assertEquals(DelegatedAuthenticationHandler.class, authHandler.getClass());
	}

	@Test
	void createAuthorizationInterceptorTestLOCAL() {
		uaaRestClientProperties.setAuthenticationType(AuthenticationType.LOCAL);

		ClientHttpRequestInterceptor clientHttpRequestInterceptor = UAARestClientInterceptorFactory.createAuthorizationInterceptor(uaaRestClientProperties);

		TokenAcquirer tokenAcquirer = tokenAcquirer(clientHttpRequestInterceptor);

		Assertions.assertEquals(LoginEndpointTokenAcquirer.class, tokenAcquirer.getClass());
	}

	@Test
	void createAuthorizationInterceptorTestACTIVE_DIRECTORY_LDAP() {
		uaaRestClientProperties.setAuthenticationType(AuthenticationType.ACTIVE_DIRECTORY_LDAP);

		ClientHttpRequestInterceptor clientHttpRequestInterceptor = UAARestClientInterceptorFactory.createAuthorizationInterceptor(uaaRestClientProperties);

		TokenAcquirer tokenAcquirer = tokenAcquirer(clientHttpRequestInterceptor);

		Assertions.assertEquals(LoginEndpointTokenAcquirer.class, tokenAcquirer.getClass());
	}

	@Test
	void createAuthorizationInterceptorTestSAML() {
		uaaRestClientProperties.setAuthenticationType(AuthenticationType.SAML);

		ClientHttpRequestInterceptor clientHttpRequestInterceptor = UAARestClientInterceptorFactory.createAuthorizationInterceptor(uaaRestClientProperties);

		TokenAcquirer tokenAcquirer = tokenAcquirer(clientHttpRequestInterceptor);

		Assertions.assertEquals(UAAJwtSamlTokenAcquirer.class, tokenAcquirer.getClass());
	}

	@Test
	void createAuthorizationInterceptorTestOAUTH2UsePublicAccessType() {
		uaaRestClientProperties.setAuthenticationType(AuthenticationType.OAUTH2);
		OidcProperties oidcProperties = new OidcProperties();
		oidcProperties.setClientType(ClientType.PUBLIC);
		OidcProperties.PublicClientProperties publicClientProperties = new OidcProperties.PublicClientProperties();
		publicClientProperties.setLoginRelative(new UrlProperty("/auth"));
		publicClientProperties.setTokenExchangeRelative(new UrlProperty("/token"));
		publicClientProperties.setClientId("clientIdTest");
		publicClientProperties.setRealmName("realmNameTest");
		publicClientProperties.setIdpBase(new UrlProperty("http://localhost:9090"));
		SsoProperties ssoProperties = new SsoProperties();
		ssoProperties.setUsernameXpath("//input[@name='username']");
		ssoProperties.setPasswordXpath("//input[@name='password']");
		ssoProperties.setLoginButtonXpath("//button[@name='login']");
		publicClientProperties.setSsoConfiguration(ssoProperties);
		oidcProperties.setPublicClient(publicClientProperties);
		uaaRestClientProperties.getAuthenticationConfiguration().setOidc(oidcProperties);
		ClientHttpRequestInterceptor clientHttpRequestInterceptor = UAARestClientInterceptorFactory.createAuthorizationInterceptor(uaaRestClientProperties);
		TokenAcquirer tokenAcquirer = tokenAcquirer(clientHttpRequestInterceptor);
		Assertions.assertEquals(UAAOauth2PublicTokenAcquirer.class, tokenAcquirer.getClass());
	}

	@Test
	void createAuthorizationInterceptorTestOAUTH2NotUsePublicAccessType() {
		uaaRestClientProperties.setAuthenticationType(AuthenticationType.OAUTH2);
		OidcProperties oidcProperties = new OidcProperties();
		oidcProperties.setClientType(ClientType.CONFIDENTIAL);
		OidcProperties.ConfidentialClientProperties confidentialClientProperties = new OidcProperties.ConfidentialClientProperties();
		confidentialClientProperties.setLoginRelative(new UrlProperty("/token"));
		confidentialClientProperties.setClientId("clientIdTest");
		confidentialClientProperties.setRealmName("realmNameTest");
		confidentialClientProperties.setIdpBase(new UrlProperty("http://localhost:9090"));
		confidentialClientProperties.setClientSecret("secret");
		oidcProperties.setConfidentialClient(confidentialClientProperties);
		uaaRestClientProperties.getAuthenticationConfiguration().setOidc(oidcProperties);

		ClientHttpRequestInterceptor clientHttpRequestInterceptor = UAARestClientInterceptorFactory.createAuthorizationInterceptor(uaaRestClientProperties);

		TokenAcquirer tokenAcquirer = tokenAcquirer(clientHttpRequestInterceptor);

		Assertions.assertEquals(UAAOauth2ConfidentialTokenAcquirer.class, tokenAcquirer.getClass());
	}

	@Test
	void createAuthorizationInterceptorTestCertificate() {
		uaaRestClientProperties.setAuthenticationType(AuthenticationType.CERTIFICATE);
		uaaRestClientProperties.getAuthenticationConfiguration().getCertificate().setKeyStore("KEYSTORE");

		ClientHttpRequestInterceptor clientHttpRequestInterceptor = UAARestClientInterceptorFactory.createAuthorizationInterceptor(uaaRestClientProperties);

		TokenAcquirer tokenAcquirer = tokenAcquirer(clientHttpRequestInterceptor);

		Assertions.assertEquals(UAACertificateTokenAcquirer.class, tokenAcquirer.getClass());
	}

	@Test
	void createAuthorizationInterceptorTestAPIKey() {
		uaaRestClientProperties.setAuthenticationType(AuthenticationType.CERTIFICATE);
		uaaRestClientProperties.setApiKeyResource("APIKey");

		ClientHttpRequestInterceptor clientHttpRequestInterceptor = UAARestClientInterceptorFactory.createAuthorizationInterceptor(uaaRestClientProperties);

		TokenAcquirer tokenAcquirer = tokenAcquirer(clientHttpRequestInterceptor);

		Assertions.assertEquals(UAACertificateTokenAcquirer.class, tokenAcquirer.getClass());
	}

	@Test
	void createAuthorizationInterceptorTestExceptionWithDataStoreResource() {
		uaaRestClientProperties.setAuthenticationType(AuthenticationType.LOCAL);
		Resource resource = new DefaultResourceLoader().getResource("classpath:/fileNotFound.txt");
		uaaRestClientProperties.setAuthorizationDataStore(resource);

		RuntimeException runtimeException =
			Assertions.assertThrows(RuntimeException.class, () -> UAARestClientInterceptorFactory.createAuthorizationInterceptor(uaaRestClientProperties));
		Assertions.assertEquals(
			"Unable to load data store, the file of the configured resource [class path resource [fileNotFound.txt]] is not accessible",
			runtimeException.getMessage());
	}

	@Test
	void createAcceptHeaderInterceptorTest() {
		ClientHttpRequestInterceptor clientHttpRequestInterceptor = UAARestClientInterceptorFactory.createAcceptHeaderInterceptor();

		Assertions.assertEquals(AcceptHeaderInterceptor.class, clientHttpRequestInterceptor.getClass());
	}

	private SingleThreadAuthenticationHandler singleThreadAuthenticationHandler(ClientHttpRequestInterceptor clientHttpRequestInterceptor) {
		Assertions.assertEquals(AuthorizationInterceptor.class, clientHttpRequestInterceptor.getClass());

		AuthorizationInterceptor authorizationInterceptor = (AuthorizationInterceptor) clientHttpRequestInterceptor;
		AuthenticationHandler authHandler = (AuthenticationHandler) ReflectionTestUtils.getField(authorizationInterceptor, "authenticationHandler");
		Assertions.assertEquals(SingleThreadAuthenticationHandler.class, authHandler.getClass());

		SingleThreadAuthenticationHandler singleThreadAuthenticationHandler = (SingleThreadAuthenticationHandler) authHandler;
		return singleThreadAuthenticationHandler;
	}

	private TokenAcquirer tokenAcquirer(ClientHttpRequestInterceptor clientHttpRequestInterceptor) {
		SingleThreadAuthenticationHandler singleThreadAuthenticationHandler = singleThreadAuthenticationHandler(clientHttpRequestInterceptor);
		TokenAcquirer tokenAcquirer = (TokenAcquirer) ReflectionTestUtils.getField(singleThreadAuthenticationHandler, "tokenAcquirer");
		return tokenAcquirer;
	}

}