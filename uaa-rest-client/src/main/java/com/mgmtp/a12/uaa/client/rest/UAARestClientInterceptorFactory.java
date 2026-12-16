// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

import org.springframework.cache.CacheManager;
import org.springframework.http.client.ClientHttpRequestInterceptor;

import com.mgmtp.a12.connector.rest.AcceptHeaderInterceptor;
import com.mgmtp.a12.uaa.client.rest.auth.AuthenticationHandler;
import com.mgmtp.a12.uaa.client.rest.auth.AuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.TokenAcquirer;
import com.mgmtp.a12.uaa.client.rest.auth.TokenRefresher;
import com.mgmtp.a12.uaa.client.rest.auth.TokenValidator;
import com.mgmtp.a12.uaa.client.rest.auth.internal.AuthorizationInterceptor;
import com.mgmtp.a12.uaa.client.rest.auth.internal.DelegatedAuthenticationHandler;
import com.mgmtp.a12.uaa.client.rest.auth.internal.SingleThreadAuthenticationHandler;
import com.mgmtp.a12.uaa.client.rest.auth.internal.delegated.AuthorizationDataHolder;
import com.mgmtp.a12.uaa.client.rest.auth.internal.store.AtomicAuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.internal.store.DelegatingAuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.internal.store.PersistingAuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.internal.store.ThreadLocalAuthorizationDataStore;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.RefreshTokenScheduler;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.TokenType;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.UAACertificateTokenAcquirer;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.jwt.JwtTokenRefresher;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.jwt.JwtTokenValidator;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.jwt.LoginEndpointTokenAcquirer;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.jwt.UAAJwtSamlTokenAcquirer;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.oauth2.ClientType;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.oauth2.Oauth2TokenRefresher;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.oauth2.Oauth2TokenValidator;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.oauth2.UAAOauth2ConfidentialTokenAcquirer;
import com.mgmtp.a12.uaa.client.rest.auth.token.internal.oauth2.UAAOauth2PublicTokenAcquirer;
import com.mgmtp.a12.uaa.client.rest.cache.CacheNameMapper;
import com.mgmtp.a12.uaa.client.rest.cache.internal.CacheInterceptor;
import com.mgmtp.a12.uaa.client.rest.cache.internal.CacheService;
import com.mgmtp.a12.uaa.client.rest.config.AuthenticationType;
import com.mgmtp.a12.uaa.client.rest.config.properties.OidcProperties;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;

public final class UAARestClientInterceptorFactory {

	/**
	 * Creates a stand-alone authorization interceptor.
	 * <p>
	 * The interceptor renews its token on a scheduler thread of its own, and this method returns no handle to stop it, so
	 * that thread lives until the JVM ends. That is fine for a client the application keeps for its whole runtime. An
	 * application that creates clients repeatedly should use
	 * {@link #createAuthorizationInterceptorWithCaching(UAARestClientProperties, CacheManager, CacheNameMapper...)}
	 * instead and close the configuration it returns.
	 */
	public static ClientHttpRequestInterceptor createAuthorizationInterceptor(UAARestClientProperties configuration) {
		return createAuthorizationInterceptorWithCaching(configuration, null, new CacheNameMapper[] {}).getAuthorizationInterceptor();

	}

	/**
	 * Creates an authorization interceptor together with the caching infrastructure of a UAA REST client.
	 * <p>
	 * The returned configuration owns the token renewal of this client, which runs on a scheduler thread of its own. A
	 * client that the application keeps for its whole runtime needs no further handling. An application that creates
	 * clients repeatedly should close the configuration of a client it no longer uses, because each client keeps its own
	 * thread until it is closed. With the Spring Boot autoconfiguration this is taken care of: the configuration is
	 * closed together with the application context. Closing one configuration never affects the token renewal of another
	 * UAA REST client in the same JVM.
	 * @return the authorization configuration of the client, closeable once the client is no longer used.
	 */
	public static UAARestClientAuthorizationConfig createAuthorizationInterceptorWithCaching(UAARestClientProperties configuration, CacheManager cacheManager,
		CacheNameMapper... cacheNameMappers) {
		AuthorizationInterceptor authorizationInterceptor;
		CacheInterceptor cacheInterceptor = null;
		CacheService cacheService = null;

		RefreshTokenScheduler refreshTokenScheduler = new RefreshTokenScheduler();

		try {
			AuthenticationHandler authHandler;
			AuthorizationDataStore authorizationDataStore;
			if (configuration.getAuthenticationType() == AuthenticationType.DELEGATED) {
				authHandler = configureDelegatedAuthentication();
				authorizationDataStore = AuthorizationDataHolder.getCredentialContext();
			} else {
				DelegatingAuthorizationDataStore delegatingAuthorizationDataStore = createAuthorizationDataStore(configuration);
				RegularAuthenticationHolder regularAuthentication =
					configureRegularAuthentication(configuration, delegatingAuthorizationDataStore, refreshTokenScheduler);
				authHandler = regularAuthentication.authenticationHandler;
				regularAuthentication.persistingDataStore.ifPresent(delegatingAuthorizationDataStore::addAuthorizationStore);
				authorizationDataStore = delegatingAuthorizationDataStore;
			}

			authorizationInterceptor =
				new AuthorizationInterceptor(configuration.getAuthenticationType(), authHandler, configuration.getUaaBase().getUrl(),
					configuration.getAuthorizationHeaderName());
			if ((cacheNameMappers.length > 0) && (cacheManager != null)) {
				cacheService = new CacheService(authorizationDataStore, cacheManager, Arrays.asList(cacheNameMappers));
				cacheInterceptor = new CacheInterceptor(cacheService);
			}
		} catch (IOException | RuntimeException e) {
			refreshTokenScheduler.close();
			if (e instanceof RuntimeException runtimeException) {
				throw runtimeException;
			}
			throw new IllegalStateException("Unable to load data store [%s] configured for the authentication type [%s]"
				.formatted(configuration.getAuthorizationDataStore(), configuration.getAuthenticationType()), e);
		}
		return new UAARestClientAuthorizationConfig(authorizationInterceptor, cacheInterceptor, cacheService, refreshTokenScheduler);
	}

	private static AuthenticationHandler configureDelegatedAuthentication() {
		return new DelegatedAuthenticationHandler();
	}

	private static DelegatingAuthorizationDataStore createAuthorizationDataStore(UAARestClientProperties uaaRestClientProperties) {
		List<AuthorizationDataStore> stores = new LinkedList<>();
		AuthenticationType authType = uaaRestClientProperties.getAuthenticationType();
		boolean isCertificateOrAPIKey =
			authType == AuthenticationType.CERTIFICATE ||
				authType == AuthenticationType.API_KEY;

		if (isCertificateOrAPIKey) {
			stores.add(new ThreadLocalAuthorizationDataStore());
		} else {
			stores.add(new AtomicAuthorizationDataStore());
		}

		return new DelegatingAuthorizationDataStore(stores);

	}

	private static RegularAuthenticationHolder configureRegularAuthentication(UAARestClientProperties uaaRestClientProperties,
		AuthorizationDataStore authorizationDataStore, RefreshTokenScheduler refreshTokenScheduler) throws IOException {
		TokenAcquirer tokenAcquirer;
		TokenRefresher tokenRefresher;
		TokenValidator tokenValidator;
		Optional<PersistingAuthorizationDataStore> persistingDataStore = Optional.empty();
		switch (uaaRestClientProperties.getAuthenticationType()) {
		case SAML:
			tokenRefresher = new JwtTokenRefresher(uaaRestClientProperties, authorizationDataStore);
			tokenAcquirer = new UAAJwtSamlTokenAcquirer(uaaRestClientProperties, authorizationDataStore, tokenRefresher, refreshTokenScheduler);
			tokenValidator = new JwtTokenValidator(uaaRestClientProperties.getUaaBase().getUrl());
			persistingDataStore = createPersistingDataStore(uaaRestClientProperties, tokenRefresher, tokenValidator, refreshTokenScheduler);
			break;
		case OAUTH2:
			tokenRefresher = new Oauth2TokenRefresher(uaaRestClientProperties, authorizationDataStore);
			OidcProperties oidcProperties = uaaRestClientProperties.getAuthenticationConfiguration().getOidc();
			if (uaaRestClientProperties.getAuthenticationConfiguration().getOidc().getClientType() == ClientType.PUBLIC) {
				tokenAcquirer = new UAAOauth2PublicTokenAcquirer(uaaRestClientProperties, authorizationDataStore, tokenRefresher, refreshTokenScheduler);
				tokenValidator = new Oauth2TokenValidator(oidcProperties.getPublicClient());
			} else {
				tokenAcquirer = new UAAOauth2ConfidentialTokenAcquirer(uaaRestClientProperties, authorizationDataStore, tokenRefresher, refreshTokenScheduler);
				tokenValidator = new Oauth2TokenValidator(oidcProperties.getConfidentialClient());
			}
			persistingDataStore = createPersistingDataStore(uaaRestClientProperties, tokenRefresher, tokenValidator, refreshTokenScheduler);
			break;
		case CERTIFICATE:
			tokenAcquirer = new UAACertificateTokenAcquirer(uaaRestClientProperties.getAuthenticationConfiguration().getCertificate().getKeyStore());
			break;
		case API_KEY:
			tokenAcquirer = new UAACertificateTokenAcquirer(uaaRestClientProperties.getApiKeyResource(), TokenType.API_KEY);
			break;
		default:
			tokenRefresher = new JwtTokenRefresher(uaaRestClientProperties, authorizationDataStore);
			tokenAcquirer = new LoginEndpointTokenAcquirer(uaaRestClientProperties, authorizationDataStore, tokenRefresher, refreshTokenScheduler);
			tokenValidator = new JwtTokenValidator(uaaRestClientProperties.getUaaBase().getUrl());
			persistingDataStore = createPersistingDataStore(uaaRestClientProperties, tokenRefresher, tokenValidator, refreshTokenScheduler);
		}

		AuthenticationHandler authHandler =
			new SingleThreadAuthenticationHandler(uaaRestClientProperties, authorizationDataStore, tokenAcquirer, refreshTokenScheduler);
		return new RegularAuthenticationHolder(authHandler, persistingDataStore);
	}

	private static Optional<PersistingAuthorizationDataStore> createPersistingDataStore(UAARestClientProperties configuration, TokenRefresher tokenRefresher,
		TokenValidator tokenValidator, RefreshTokenScheduler refreshTokenScheduler) throws IOException {

		return Optional
			.of(configuration)
			.filter(config -> config.getAuthorizationDataStore() != null)
			.map(config -> {
				try {
					return config.getAuthorizationDataStore().getFile().toPath();
				} catch (Exception e) {
					throw new IllegalStateException("Unable to load data store, the file of the configured resource [%s] is not accessible"
						.formatted(config.getAuthorizationDataStore()), e);
				}
			})
			.map(path -> new PersistingAuthorizationDataStore(path, tokenRefresher, tokenValidator, refreshTokenScheduler));
	}

	public static ClientHttpRequestInterceptor createAcceptHeaderInterceptor() {
		return new AcceptHeaderInterceptor();
	}

	private static class RegularAuthenticationHolder {
		private AuthenticationHandler authenticationHandler;
		private Optional<PersistingAuthorizationDataStore> persistingDataStore;

		public RegularAuthenticationHolder(AuthenticationHandler authenticationHandler, Optional<PersistingAuthorizationDataStore> persistingDataStore) {
			this.authenticationHandler = authenticationHandler;
			this.persistingDataStore = persistingDataStore;
		}

	}
}
