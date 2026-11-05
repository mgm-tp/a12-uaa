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
 * THIS SOFTWARE IS PROVIDED “AS IS” AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
package com.mgmtp.a12.uaa.authentication.autoconfigure;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import jakarta.annotation.PostConstruct;
import jakarta.inject.Inject;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.core.env.Environment;
import org.springframework.core.io.Resource;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.introspection.SpringOpaqueTokenIntrospector;
import org.springframework.util.Assert;
import org.springframework.util.StreamUtils;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationProperties.Oauth2Properties.ResourceServer.Tenant;
import com.mgmtp.a12.uaa.authentication.AuthenticationType;
import com.mgmtp.a12.uaa.authentication.ConditionalOnAuthentication;
import com.mgmtp.a12.uaa.authentication.oauth2.Oauth2GrantedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.oauth2.internal.DelegatedAuthorityConverter;
import com.mgmtp.a12.uaa.authentication.oauth2.internal.DelegatedJWTDecoder;
import com.mgmtp.a12.uaa.authentication.oauth2.internal.OpaqueTokenDecoder;

@ConditionalOnAuthentication(AuthenticationType.OAUTH2)
public class Oauth2SecurityAutoConfiguration {

	private static final Logger LOGGER = LoggerFactory.getLogger(Oauth2SecurityAutoConfiguration.class);

	@Inject
	private AuthenticationProperties authenticationProperties;

	@Inject
	private Environment environment;

	// Warn at startup when OAuth discovery is enabled but tokens are not bound to this resource.
	// Warn-only; validation behavior is unchanged.
	@PostConstruct
	void verifyTokenBindingForDiscovery() {
		collectTokenBindingWarnings().forEach(LOGGER::warn);
	}

	// Package-private and side-effect free so the detection can be unit-tested without a Spring context.
	List<String> collectTokenBindingWarnings() {
		if (!authenticationProperties.getOauth2().getOauthDiscovery().isEnabled()) {
			return Collections.emptyList();
		}
		List<String> warnings = new ArrayList<>();
		List<Tenant> tenants = authenticationProperties.getOauth2().getResourceserver().getTenants();
		for (int i = 0; i < tenants.size(); i++) {
			Tenant.Jwt jwt = tenants.get(i).getJwt();
			boolean isJwtTenant = StringUtils.isNotBlank(jwt.getIssuerUri())
				|| StringUtils.isNotBlank(jwt.getJwkSetUri())
				|| Objects.nonNull(jwt.getPublicKeyLocation());
			if (!isJwtTenant) {
				continue;
			}
			if (CollectionUtils.isEmpty(jwt.getAudiences())) {
				warnings.add(("OAuth discovery enabled but resourceserver.tenants[%d].jwt has no 'audiences'; "
					+ "tokens are not bound to this resource.").formatted(i));
			}
			if (StringUtils.isBlank(jwt.getIssuerUri())) {
				warnings.add(("OAuth discovery enabled but resourceserver.tenants[%d].jwt has no 'issuer-uri'; "
					+ "issuer validation is not applied.").formatted(i));
			}
		}
		warnings.addAll(springStandardBindingWarnings());
		return warnings;
	}

	// Also check Spring's own spring.security.oauth2.resourceserver.jwt.* configuration.
	private List<String> springStandardBindingWarnings() {
		String issuerUri = environment.getProperty("spring.security.oauth2.resourceserver.jwt.issuer-uri");
		String jwkSetUri = environment.getProperty("spring.security.oauth2.resourceserver.jwt.jwk-set-uri");
		if (StringUtils.isAllBlank(issuerUri, jwkSetUri)) {
			return Collections.emptyList();
		}
		List<String> warnings = new ArrayList<>();
		if (StringUtils.isBlank(environment.getProperty("spring.security.oauth2.resourceserver.jwt.audiences"))) {
			warnings.add("OAuth discovery enabled but spring.security.oauth2.resourceserver.jwt has no "
				+ "'audiences'; tokens are not bound to this resource.");
		}
		if (StringUtils.isBlank(issuerUri)) {
			warnings.add("OAuth discovery enabled but spring.security.oauth2.resourceserver.jwt has no "
				+ "'issuer-uri'; issuer validation is not applied.");
		}
		return warnings;
	}

	/**
	 * Default implementation if project doesn't have its own.
	 */
	@ConditionalOnMissingBean(Oauth2GrantedAuthorityConverter.class)
	@Bean
	public Oauth2GrantedAuthorityConverter defaultGrantedAuthoritiesConverter() {
		return new DelegatedAuthorityConverter();
	}

	private byte[] getKeySpec(String keyValue) {
		keyValue = keyValue.replace("-----BEGIN PUBLIC KEY-----", "").replace("-----END PUBLIC KEY-----", "");
		return Base64.getMimeDecoder().decode(keyValue);
	}

	@Bean
	@Conditional(MultiTenantsCondition.class)
	JwtDecoder multiTenantsDecoder() throws Exception {
		List<Tenant> tenants = authenticationProperties.getOauth2().getResourceserver().getTenants();
		List<JwtDecoder> jwtDecoders = new ArrayList<>();
		for (Tenant tenant : tenants) {
			createFromJwt(tenant.getJwt()).ifPresent(jwtDecoders::add);
			createFromOpaqueToken(tenant.getOpaquetoken()).ifPresent(jwtDecoders::add);
		}
		return new DelegatedJWTDecoder(jwtDecoders.toArray(new JwtDecoder[0]));
	}

	//	/**
	//	 * Fallback JwtDecoder for single-tenant configuration using standard Spring Boot OAuth2 properties.
	//	 * This is needed because Spring Boot 4/Spring Security 7 no longer auto-configures JwtDecoder.
	//	 */
	//	@Bean
	//	@ConditionalOnMissingBean(JwtDecoder.class)
	//	@ConditionalOnProperty(name = "spring.security.oauth2.resourceserver.jwt.jwk-set-uri")
	//	JwtDecoder jwtDecoderByJwkSetUri(
	//			@Value("${spring.security.oauth2.resourceserver.jwt.jwk-set-uri}") String jwkSetUri,
	//			@Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri:}") String issuerUri) {
	//		NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
	//		if (StringUtils.isNotBlank(issuerUri)) {
	//			decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(issuerUri));
	//		}
	//		return decoder;
	//	}
	//
	//	/**
	//	 * Fallback JwtDecoder for single-tenant configuration using issuer-uri only.
	//	 * This is needed because Spring Boot 4/Spring Security 7 no longer auto-configures JwtDecoder.
	//	 */
	//	@Bean
	//	@ConditionalOnMissingBean(JwtDecoder.class)
	//	@ConditionalOnProperty(name = "spring.security.oauth2.resourceserver.jwt.issuer-uri", matchIfMissing = false)
	//	JwtDecoder jwtDecoderByIssuerUri(
	//			@Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}") String issuerUri) {
	//		return NimbusJwtDecoder.withIssuerLocation(issuerUri).build();
	//	}

	private Optional<JwtDecoder> createFromJwt(Tenant.Jwt jwt) throws Exception {
		String issuerUri = jwt.getIssuerUri();
		String jwkSetUri = jwt.getJwkSetUri();
		List<String> audiences = jwt.getAudiences();
		Resource publicKeyResource = jwt.getPublicKeyLocation();
		List<SignatureAlgorithm> algs = jwt.getJwsAlgorithms().stream().map(SignatureAlgorithm::from).toList();
		// Issuer binding: createDefaultWithIssuer adds JwtIssuerValidator + timestamp/default
		// checks. Without an issuerUri only the default checks apply (no issuer validation).
		OAuth2TokenValidator<Jwt> validator = StringUtils.isBlank(issuerUri) ? JwtValidators.createDefault() : JwtValidators.createDefaultWithIssuer(issuerUri);
		// Audience binding: reject tokens whose 'aud' does not include a configured audience,
		// so a token minted for another resource is not accepted here. Applied only when audiences are set.
		if (CollectionUtils.isNotEmpty(audiences)) {
			validator = new DelegatingOAuth2TokenValidator<>(validator,
				new JwtClaimValidator<List<String>>(JwtClaimNames.AUD, aud -> aud != null && !Collections.disjoint(aud, audiences)));
		}
		if (StringUtils.isNotBlank(jwkSetUri)) {
			NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri)
				.jwsAlgorithms(signatureAlgorithms -> signatureAlgorithms.addAll(algs)).build();
			decoder.setJwtValidator(validator);
			return Optional.of(decoder);
		} else if (StringUtils.isNotBlank(issuerUri)) {
			NimbusJwtDecoder decoder = NimbusJwtDecoder.withIssuerLocation(issuerUri).build();
			decoder.setJwtValidator(validator);
			return Optional.of(decoder);
		} else if (Objects.nonNull(publicKeyResource)) {
			RSAPublicKey publicKey = (RSAPublicKey) KeyFactory.getInstance("RSA")
				.generatePublic(new X509EncodedKeySpec(getKeySpec(readPublicKey(jwt.getPublicKeyLocation()))));
			NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(publicKey)
				.signatureAlgorithm(SignatureAlgorithm.from(exactlyOneAlgorithm(jwt.getJwsAlgorithms())))
				.build();
			decoder.setJwtValidator(validator); // validator here is always JwtValidators.createDefault() because issuer uri is always null
			return Optional.of(decoder);
		}
		return Optional.empty();
	}

	private String readPublicKey(Resource location) throws IOException {
		String key = "mgmtp.a12.uaa.authentication.oauth2.resourceserver.tenants[].jwt.public-key-location";
		Assert.notNull(location, "PublicKeyLocation must not be null");
		if (!location.exists()) {
			throw new IllegalStateException("Property %s with value '%s' is invalid: Public key location does not exist".formatted(
				key, location));
		}
		try (InputStream inputStream = location.getInputStream()) {
			return StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);
		}
	}

	private String exactlyOneAlgorithm(List<String> algorithms) {
		int count = (algorithms != null) ? algorithms.size() : 0;
		if (count != 1) {
			throw new IllegalStateException(
				"Creating a JWT decoder using a public key requires exactly one JWS algorithm but " + count
					+ " were configured");
		}
		return algorithms.get(0);
	}

	private Optional<JwtDecoder> createFromOpaqueToken(Tenant.OpaqueToken opaqueToken) {
		String introspectionUri = opaqueToken.getIntrospectionUri();
		String clientId = opaqueToken.getClientId();
		String clientSecret = opaqueToken.getClientSecret();
		if (StringUtils.isNoneBlank(introspectionUri, clientId, clientSecret)) {
			SpringOpaqueTokenIntrospector introspector = SpringOpaqueTokenIntrospector
				.withIntrospectionUri(introspectionUri)
				.clientId(clientId)
				.clientSecret(clientSecret)
				.build();
			return Optional.of(new OpaqueTokenDecoder(introspector));
		}
		return Optional.empty();
	}

}
