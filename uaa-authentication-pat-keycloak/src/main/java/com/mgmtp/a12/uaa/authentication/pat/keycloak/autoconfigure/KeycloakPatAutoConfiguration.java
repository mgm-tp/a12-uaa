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
package com.mgmtp.a12.uaa.authentication.pat.keycloak.autoconfigure;

import java.util.Optional;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.pat.PatConverter;
import com.mgmtp.a12.uaa.authentication.pat.PatGrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakPatProperties;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.KeycloakUserLoader;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.internal.DefaultKeycloakUserLoader;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.internal.KeycloakPatGrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.internal.KeycloakPatPrincipalConverter;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.internal.KeycloakPatPropertyExtractor;
import com.mgmtp.a12.uaa.authentication.pat.keycloak.internal.KeycloakUserRecordCache;
import com.mgmtp.a12.uaa.authentication.principal.PrincipalProcessor;
import com.mgmtp.a12.uaa.authentication.principal.PropertyExtractor;
import com.mgmtp.a12.uaa.authentication.principal.pat.internal.PatPrincipalConverter;

/**
 * Wires the Keycloak-backed PAT principal construction: the user loader, its cache, the authority converter, the
 * principal converter and the property extractor.
 * <p>
 * Everything stays dormant until {@code mgmtp.a12.uaa.authentication.pat.keycloak.auth-server-url} is set, so an
 * application can ship this artifact and still resolve PAT principals from its own user store.
 */
@Configuration
@ConditionalOnAuthentication(AuthenticationType.PERSONAL_ACCESS_TOKEN)
@ConditionalOnProperty(prefix = KeycloakPatProperties.PREFIX, name = "auth-server-url")
@EnableConfigurationProperties(KeycloakPatProperties.class)
public class KeycloakPatAutoConfiguration {

	/**
	 * The Admin API backed loader, suppressed by a {@link KeycloakUserLoader} the application declares — the extension
	 * point for a realm that is not reachable through the Admin API. Everything else here reads through whichever loader
	 * is in play.
	 * <p>
	 * The loader owns its admin client and closes it with the context, through the inferred destroy method of
	 * {@link AutoCloseable}.
	 */
	@Bean
	@ConditionalOnMissingBean(KeycloakUserLoader.class)
	public KeycloakUserLoader keycloakPatUserLoader(KeycloakPatProperties properties) {
		return new DefaultKeycloakUserLoader(properties);
	}

	/**
	 * Caching the Keycloak user data is recommended but optional, so the {@link CacheManager} is looked up through an
	 * {@link ObjectProvider} and an application without one still starts, with a warning.
	 */
	@Bean
	@ConditionalOnMissingBean(KeycloakUserRecordCache.class)
	public KeycloakUserRecordCache keycloakUserRecordCache(ObjectProvider<CacheManager> cacheManager,
			KeycloakPatProperties properties) {
		return new KeycloakUserRecordCache(cacheManager.getIfAvailable(), properties.getUserRecordCacheName());
	}

	@Bean
	@ConditionalOnMissingBean(PatGrantedAuthorityConverter.class)
	public PatGrantedAuthorityConverter keycloakPatGrantedAuthorityConverter(KeycloakUserRecordCache userRecordCache,
			KeycloakUserLoader userLoader, KeycloakPatProperties properties) {
		return new KeycloakPatGrantedAuthorityConverter(userRecordCache, userLoader, properties);
	}

	/**
	 * Replaces the default {@link PatPrincipalConverter} with the subclass that also checks the user's {@code enabled}
	 * flag, so a user disabled or deleted in Keycloak stops authenticating with the tokens they own.
	 * <p>
	 * {@code ignored} plus {@link Primary} make this win over the default converter regardless of the evaluation order of
	 * the two auto-configurations. A {@link PatConverter} the application declares still wins over both.
	 */
	@Bean
	@Primary
	@ConditionalOnMissingBean(value = PatConverter.class, ignored = PatPrincipalConverter.class)
	public PatConverter keycloakPatPrincipalConverter(PrincipalProcessor principalProcessor,
			Optional<PatGrantedAuthorityConverter> authorityConverter, KeycloakUserRecordCache userRecordCache,
			KeycloakUserLoader userLoader) {
		return new KeycloakPatPrincipalConverter(principalProcessor, authorityConverter, userRecordCache, userLoader);
	}

	@Bean
	public PropertyExtractor<PatTokenRecord> keycloakPatPropertyExtractor(KeycloakUserRecordCache userRecordCache,
			KeycloakUserLoader userLoader) {
		return new KeycloakPatPropertyExtractor(userRecordCache, userLoader);
	}
}
