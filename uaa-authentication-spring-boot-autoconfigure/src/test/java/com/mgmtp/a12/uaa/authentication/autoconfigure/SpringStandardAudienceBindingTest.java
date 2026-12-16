// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.autoconfigure;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.util.Base64;
import java.util.Date;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.OAuth2ResourceServerAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidationException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

/**
 * A resource server configured only through {@code spring.security.oauth2.resourceserver.jwt.*} - the form the A12
 * project template generates - gets its JWT decoder from Spring Boot's own auto-configuration. These tests pin that
 * the UAA auto-configuration does not take that decoder over for a single-tenant setup, and that the Spring-standard
 * {@code audiences} property is therefore enforced: a token minted for another resource is rejected.
 */
class SpringStandardAudienceBindingTest {

	private static final String RESOURCE = "https://app.example.com";

	private static final KeyPair KEY_PAIR = generateKeyPair();

	private static final Path PUBLIC_KEY_FILE = writePublicKeyPem(KEY_PAIR);

	private final WebApplicationContextRunner runner = new WebApplicationContextRunner()
			.withConfiguration(AutoConfigurations.of(OAuth2ResourceServerAutoConfiguration.class))
			.withUserConfiguration(Oauth2SecurityAutoConfiguration.class, SupportConfig.class)
			.withPropertyValues("mgmtp.a12.uaa.authentication.types=OAUTH2",
					"spring.security.oauth2.resourceserver.jwt.public-key-location=file:" + PUBLIC_KEY_FILE,
					"spring.security.oauth2.resourceserver.jwt.audiences=" + RESOURCE);

	@Test
	void springBootProvidesTheDecoderForASingleTenantSetup() {
		runner.run(context -> {
			Assertions.assertEquals(1, context.getBeansOfType(JwtDecoder.class).size());
			// the decoder is Spring Boot's, not the UAA multi-tenant delegate
			Assertions.assertInstanceOf(NimbusJwtDecoder.class, context.getBean(JwtDecoder.class));
		});
	}

	@Test
	void rejectsATokenMintedForAnotherResource() {
		runner.run(context -> {
			JwtDecoder decoder = context.getBean(JwtDecoder.class);
			String foreignToken = signToken("https://other.example.com");
			JwtValidationException failure = Assertions.assertThrows(JwtValidationException.class,
				() -> decoder.decode(foreignToken));
			Assertions.assertTrue(failure.getMessage().toLowerCase().contains("aud"), failure.getMessage());
		});
	}

	@Test
	void acceptsATokenBoundToThisResource() {
		runner.run(context -> {
			JwtDecoder decoder = context.getBean(JwtDecoder.class);
			String token = signToken(RESOURCE);
			Assertions.assertEquals("user", decoder.decode(token).getSubject());
		});
	}

	private static String signToken(String audience) throws Exception {
		Date now = new Date();
		JWTClaimsSet claims = new JWTClaimsSet.Builder()
			.subject("user")
			.audience(audience)
			.issueTime(now)
			.expirationTime(new Date(now.getTime() + 600_000))
			.build();
		SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), claims);
		jwt.sign(new RSASSASigner((RSAPrivateKey) KEY_PAIR.getPrivate()));
		return jwt.serialize();
	}

	private static KeyPair generateKeyPair() {
		try {
			KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
			generator.initialize(2048);
			return generator.generateKeyPair();
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	private static Path writePublicKeyPem(KeyPair keyPair) {
		try {
			String pem = "-----BEGIN PUBLIC KEY-----\n"
				+ Base64.getMimeEncoder().encodeToString(keyPair.getPublic().getEncoded())
				+ "\n-----END PUBLIC KEY-----\n";
			Path file = Files.createTempFile("uaa-test-public-key", ".pem");
			file.toFile().deleteOnExit();
			Files.writeString(file, pem);
			return file;
		} catch (Exception e) {
			throw new IllegalStateException(e);
		}
	}

	@Configuration
	@EnableConfigurationProperties(AuthenticationAutoconfigProperties.class)
	static class SupportConfig {

		@Bean
		AuthenticationProperties authenticationProperties(AuthenticationAutoconfigProperties properties) {
			return properties.getAuthentication();
		}
	}
}
