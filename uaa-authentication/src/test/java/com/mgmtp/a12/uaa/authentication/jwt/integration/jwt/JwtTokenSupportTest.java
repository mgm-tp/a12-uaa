// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.integration.jwt;

import java.text.ParseException;
import java.util.List;
import java.util.stream.IntStream;

import jakarta.inject.Inject;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.internal.UAASpringJsonHandler;
import com.mgmtp.a12.uaa.authentication.jwt.JwtTokenData;
import com.mgmtp.a12.uaa.authentication.jwt.JwtTokenStorage;
import com.mgmtp.a12.uaa.authentication.jwt.encryption.internal.BypassingEncoder;
import com.mgmtp.a12.uaa.authentication.jwt.encryption.internal.DeflateEncoder;
import com.mgmtp.a12.uaa.authentication.jwt.encryption.internal.HuffmanEncoder;
import com.mgmtp.a12.uaa.authentication.jwt.integration.TestExtendedJacksonModule;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenGenerator;
import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenVerifier;
import com.mgmtp.a12.uaa.authentication.jwt.internal.SimpleJwtTokenStorage;
import com.mgmtp.a12.uaa.authentication.principal.internal.serialization.UAAUserJacksonModule;
import com.mgmtp.a12.uaa.authentication.utils.TokenTester;
import com.mgmtp.a12.uaa.authentication.utils.UserDataCreator;
import com.nimbusds.jose.CompressionAlgorithm;
import com.nimbusds.jose.JWEObject;

@ExtendWith(SpringExtension.class)
@SuppressWarnings("removal")
public class JwtTokenSupportTest {

	@Inject
	private JwtTokenStorage jwtTokenStorage;

	@Inject
	@Qualifier(value = "huffmanEncoderJwtTokenGeneratorSupport100false")
	private JwtTokenGenerator huffmanEncoderJwtTokenGenerator100False;

	@Inject
	@Qualifier(value = "huffmanEncoderJwtTokenGeneratorSupport100true")
	private JwtTokenGenerator huffmanEncoderJwtTokenGenerator100True;
	@Inject
	@Qualifier(value = "bypassingEncoderJwtTokenGeneratorSupport1false")
	private JwtTokenGenerator bypassingEncoderJwtTokenGenerator1False;

	@Inject
	@Qualifier(value = "bypassingEncoderJwtTokenGeneratorSupport100true")
	private JwtTokenGenerator bypassingEncoderJwtTokenGenerator100True;

	@Inject
	@Qualifier(value = "bypassingEncoderJwtTokenGeneratorSupport100false")
	private JwtTokenGenerator bypassingEncoderJwtTokenGenerator100False;

	@Inject
	@Qualifier(value = "bypassingEncoderJwtTokenGeneratorSupport25false")
	private JwtTokenGenerator bypassingEncoderJwtTokenGenerator25False;

	@Inject
	@Qualifier(value = "compressedTokenJwtTokenGeneratorSupport100false")
	private JwtTokenGenerator compressedTokenJwtTokenGenerator100False;

	@Inject
	@Qualifier(value = "compressedTokenJwtTokenGeneratorSupport100true")
	private JwtTokenGenerator compressedTokenJwtTokenGenerator100True;

	@Inject
	@Qualifier(value = "compressedTokenJwtTokenVerifierSupport500false")
	private JwtTokenVerifier compressedTokenJwtTokenVerifier500False;

	@Inject
	@Qualifier(value = "compressedTokenJwtTokenVerifierSupport500true")
	private JwtTokenVerifier compressedTokenJwtTokenVerifier500True;

	@Inject
	@Qualifier(value = "huffmanEncoderJwtTokenVerifierSupport500false")
	private JwtTokenVerifier huffmanEncoderJwtTokenVerifier500False;

	@Inject
	@Qualifier(value = "huffmanEncoderJwtTokenVerifierSupport500true")
	private JwtTokenVerifier huffmanEncoderJwtTokenVerifier500True;

	@Inject
	@Qualifier(value = "bypassingEncoderJwtTokenVerifierSupport500true")
	private JwtTokenVerifier bypassingEncoderJwtTokenVerifier500True;

	@Inject
	@Qualifier(value = "bypassingEncoderJwtTokenVerifierSupport500false")
	private JwtTokenVerifier bypassingEncoderJwtTokenVerifier500False;

	@Inject
	@Qualifier(value = "bypassingEncoderJwtTokenVerifierSupport45false")
	private JwtTokenVerifier bypassingEncoderJwtTokenVerifier45False;

	@Test
	public void huffmanEncoderWithNoUserStoringDeserialization() {
		TokenTester.checkTokenData(huffmanEncoderJwtTokenGenerator100False, huffmanEncoderJwtTokenVerifier500False, false);
	}

	@Test
	public void huffmanEncoderWithUserStoringDeserialization() throws InterruptedException {
		TokenTester.checkTokenData(huffmanEncoderJwtTokenGenerator100True, huffmanEncoderJwtTokenVerifier500True, true);
		TokenTester.checkCreationTimestampForNewToken(huffmanEncoderJwtTokenGenerator100True);
		// Special character at beginning
		boolean isTokenValid = huffmanEncoderJwtTokenVerifier500True.validateToken(
			"eyJlbmMiOiJBMjU2R0NNIiwiYWxnIjoiZGlyIn0.." +
				"@3rPMd5krCHUQ_R7I.$Y98f0jwQBHV8B-yKS9WNrF8cg15DNs4cQVvaxJXXklbFcNzC2JTwdpvl_dsvvvTcYw.=5oGmLN2LisgV3NeHoj_hng").valid();
		Assertions.assertFalse(isTokenValid);
		// Special character at middle
		isTokenValid = huffmanEncoderJwtTokenVerifier500True.validateToken(
			"eyJlbmMiOiJBMjU2R0NNIiwiYWxnIjoiZGlyIn0.." +
				"3r$.PMd5krCHUQ_R7I.Y9@8f0jwQBHV8B-yKS9WNrF8cg15DNs4cQVvaxJXXklbFcNzC2JTwdpvl_dsvvvTcYw.5=oGmLN2LisgV3NeHoj_hng").valid();
		Assertions.assertFalse(isTokenValid);
		// Special character at last
		isTokenValid = huffmanEncoderJwtTokenVerifier500True.validateToken(
			"eyJlbmMiOiJBMjU2R0NNIiwiYWxnIjoiZGlyIn0.." +
				"3rPMd5krCHUQ_R7I.Y98f0jwQBHV8B-yKS9WNrF8cg15DNs4cQVvaxJXXklbFcNzC2JTwdpvl_dsvvvTcYw.5oGmLN2LisgV3NeHoj_hng=").valid();
		Assertions.assertFalse(isTokenValid);
		// null is token
		isTokenValid = huffmanEncoderJwtTokenVerifier500True.validateToken(null).valid();
		Assertions.assertFalse(isTokenValid);
	}

	@Test
	public void bypassingEncoderWithNoUserStoringDeserialization() {
		TokenTester.checkTokenData(bypassingEncoderJwtTokenGenerator100False, bypassingEncoderJwtTokenVerifier500False, false);
	}

	@Test
	public void bypassingEncoderWithUserStoringDeserialization() {
		TokenTester.checkTokenData(bypassingEncoderJwtTokenGenerator100True, bypassingEncoderJwtTokenVerifier500True, true);
	}

	@Test
	public void bypassingEncoderWithNoUserStoringWithDeserializationException() {
		//should ignore silently
		TokenTester.checkTokenData(bypassingEncoderJwtTokenGenerator100False, bypassingEncoderJwtTokenVerifier500False, false);
	}

	@Test
	public void bypassingEncoderNoUserStoringWithTokenExpiration() throws InterruptedException {
		TokenTester.checkTokenValid(bypassingEncoderJwtTokenGenerator1False, bypassingEncoderJwtTokenVerifier500False,
			jwtTokenStorage, 5, false, false);
	}

	@Test
	public void bypassingEncoderNoUserStoringWithTokenLifeTimeExpiration() throws InterruptedException {
		TokenTester.checkTokenValid(bypassingEncoderJwtTokenGenerator25False, bypassingEncoderJwtTokenVerifier45False,
			jwtTokenStorage, 50, false, false);
	}

	@Test
	public void tokenIsValid() throws InterruptedException {
		TokenTester.checkTokenValid(bypassingEncoderJwtTokenGenerator100False, bypassingEncoderJwtTokenVerifier500False,
			jwtTokenStorage, 2, false, true);
	}

	@Test
	public void validateTokenReportsValidResultForFreshToken() {
		JwtTokenData tokenData = bypassingEncoderJwtTokenGenerator100False.generateToken(
			UserDataCreator.createUser("test1", "password"));
		JwtTokenVerifier.TokenValidationResult result = bypassingEncoderJwtTokenVerifier500False.validateToken(tokenData.getToken());
		Assertions.assertTrue(result.valid());
		Assertions.assertNull(result.cause());
	}

	@Test
	public void validateTokenFlagsMalformedToken() {
		JwtTokenVerifier.TokenValidationResult result = bypassingEncoderJwtTokenVerifier500False.validateToken(
			"eyJlbmMiOiJBMjU2R0NNIiwiYWxnIjoiZGlyIn0..@notBase64Url.payload.tag");
		Assertions.assertFalse(result.valid());
		Assertions.assertTrue(result.malformed());
	}

	@Test
	public void validateTokenReportsParsingFailureWithCause() {
		JwtTokenVerifier.TokenValidationResult result = bypassingEncoderJwtTokenVerifier500False.validateToken("not-a-real-jwt");
		Assertions.assertFalse(result.valid());
		Assertions.assertTrue(result.parsingFailed());
		Assertions.assertNotNull(result.cause());
	}

	@Test
	public void validateTokenReportsExpiredToken() throws InterruptedException {
		JwtTokenData tokenData = bypassingEncoderJwtTokenGenerator1False.generateToken(
			UserDataCreator.createUser("test1", "password"));
		Thread.sleep(2000);
		JwtTokenVerifier.TokenValidationResult result = bypassingEncoderJwtTokenVerifier500False.validateToken(tokenData.getToken());
		Assertions.assertFalse(result.valid());
		Assertions.assertTrue(result.expired());
		Assertions.assertNull(result.cause());
	}

	@Test
	public void tokenIsNotValidSinceBlackList() throws InterruptedException {
		TokenTester.checkTokenValid(bypassingEncoderJwtTokenGenerator100False, bypassingEncoderJwtTokenVerifier500False,
			jwtTokenStorage, 2, true, false);
	}

	@Test
	public void tokenIsRejectedWhenTokenCompressionIsSwitched() {
		// the claims are decoded with the configured data encoder only, so switching token compression invalidates issued tokens
		String compressedToken = compressedTokenJwtTokenGenerator100False.generateToken(UserDataCreator.createUser("test1", "password")).getToken();
		Assertions.assertThrows(RuntimeException.class, () -> huffmanEncoderJwtTokenVerifier500False.unpackToken(compressedToken));
		String huffmanToken = huffmanEncoderJwtTokenGenerator100False.generateToken(UserDataCreator.createUser("test1", "password")).getToken();
		Assertions.assertThrows(RuntimeException.class, () -> compressedTokenJwtTokenVerifier500False.unpackToken(huffmanToken));
	}

	@Test
	public void compressedTokenWithNoUserStoringDeserialization() throws ParseException {
		TokenTester.checkTokenData(compressedTokenJwtTokenGenerator100False, compressedTokenJwtTokenVerifier500False, false);
		String token = compressedTokenJwtTokenGenerator100False.generateToken(UserDataCreator.createUser("test1", "password")).getToken();
		Assertions.assertEquals(CompressionAlgorithm.DEF, JWEObject.parse(token).getHeader().getCompressionAlgorithm());
	}

	@Test
	public void compressedTokenWithUserStoringDeserialization() throws ParseException {
		TokenTester.checkTokenData(compressedTokenJwtTokenGenerator100True, compressedTokenJwtTokenVerifier500True, true);
		String token = compressedTokenJwtTokenGenerator100True.generateToken(UserDataCreator.createUser("test1", "password")).getToken();
		Assertions.assertEquals(CompressionAlgorithm.DEF, JWEObject.parse(token).getHeader().getCompressionAlgorithm());
	}

	@Test
	public void uncompressedTokenHasNoCompressionHeader() throws ParseException {
		String token = bypassingEncoderJwtTokenGenerator100False.generateToken(UserDataCreator.createUser("test1", "password")).getToken();
		Assertions.assertNull(JWEObject.parse(token).getHeader().getCompressionAlgorithm());
	}

	@Test
	public void compressedTokenIsSmallerForManyAuthorities() {
		List<GrantedAuthority> authorities = IntStream.range(0, 200)
			.<GrantedAuthority>mapToObj(index -> new SimpleGrantedAuthority("Document_Read_Access_Right_" + index))
			.toList();
		UserDataCreator.CustomUser user = new UserDataCreator.CustomUser("test1", "password", authorities, UserDataCreator.createTestSubData());

		String uncompressedToken = bypassingEncoderJwtTokenGenerator100False.generateToken(user).getToken();
		String compressedToken = compressedTokenJwtTokenGenerator100False.generateToken(user).getToken();

		Assertions.assertTrue(compressedToken.length() * 3 < uncompressedToken.length(),
			"Compressed token [%d] should be much smaller than uncompressed token [%d]".formatted(compressedToken.length(), uncompressedToken.length()));
		JwtTokenData unpackedTokenData = compressedTokenJwtTokenVerifier500False.unpackToken(compressedToken);
		Assertions.assertEquals(authorities.size(), unpackedTokenData.getAuthorities().size());
	}

	@Configuration
	static class TestConfig {

		@Bean("compressedTokenJwtTokenGeneratorSupport100false")
		public JwtTokenGenerator createCompressedTokenJwtTokenGeneratorSupport100false() {
			return TokenTester.getJwtTokenGeneratorSupport(new DeflateEncoder(), 100, false, true);
		}

		@Bean("compressedTokenJwtTokenVerifierSupport500false")
		public JwtTokenVerifier createCompressedTokenJwtTokenVerifierSupport500false() {
			return TokenTester.getJwtTokenVerifierSupport(new DeflateEncoder(), 500, false);
		}

		@Bean("compressedTokenJwtTokenGeneratorSupport100true")
		public JwtTokenGenerator createCompressedTokenJwtTokenGeneratorSupport100true() {
			return TokenTester.getJwtTokenGeneratorSupport(new DeflateEncoder(), 100, true, true);
		}

		@Bean("compressedTokenJwtTokenVerifierSupport500true")
		public JwtTokenVerifier createCompressedTokenJwtTokenVerifierSupport500true() {
			return TokenTester.getJwtTokenVerifierSupport(new DeflateEncoder(), 500, true);
		}

		@Bean("huffmanEncoderJwtTokenGeneratorSupport100false")
		public JwtTokenGenerator createHuffmanEncoderJwtTokenGeneratorSupport100false() {
			return TokenTester.getJwtTokenGeneratorSupport(new HuffmanEncoder(), 100, false);
		}

		@Bean("huffmanEncoderJwtTokenVerifierSupport500false")
		public JwtTokenVerifier createHuffmanEncoderJwtTokenVerifierSupport500false() {
			return TokenTester.getJwtTokenVerifierSupport(new HuffmanEncoder(), 500, false);
		}

		@Bean("huffmanEncoderJwtTokenGeneratorSupport100true")
		public JwtTokenGenerator createHuffmanEncoderJwtTokenGeneratorSupport100true() {
			return TokenTester.getJwtTokenGeneratorSupport(new HuffmanEncoder(), 100, true);
		}

		@Bean("huffmanEncoderJwtTokenVerifierSupport500true")
		public JwtTokenVerifier createHuffmanEncoderJwtTokenVerifierSupport500true() {
			return TokenTester.getJwtTokenVerifierSupport(new HuffmanEncoder(), 500, true);
		}

		@Bean("bypassingEncoderJwtTokenGeneratorSupport1false")
		public JwtTokenGenerator createBypassingEncoderJwtTokenGeneratorSupport1false() {
			return TokenTester.getJwtTokenGeneratorSupport(new BypassingEncoder(), 1, false);
		}

		@Bean("bypassingEncoderJwtTokenGeneratorSupport100true")
		public JwtTokenGenerator createBypassingEncoderJwtTokenGeneratorSupport100true() {
			return TokenTester.getJwtTokenGeneratorSupport(new BypassingEncoder(), 100, true);
		}

		@Bean("bypassingEncoderJwtTokenVerifierSupport500true")
		public JwtTokenVerifier createNBypassingEncoderJwtTokenVerifierSupport500true() {
			return TokenTester.getJwtTokenVerifierSupport(new BypassingEncoder(), 500, true);
		}

		@Bean("bypassingEncoderJwtTokenGeneratorSupport100false")
		public JwtTokenGenerator createBypassingEncoderJwtTokenGeneratorSupport100false() {
			return TokenTester.getJwtTokenGeneratorSupport(new BypassingEncoder(), 100, false);
		}

		@Bean("bypassingEncoderJwtTokenVerifierSupport500false")
		public JwtTokenVerifier createBypassingEncoderJwtTokenVerifierSupport500false() {
			return TokenTester.getJwtTokenVerifierSupport(new BypassingEncoder(), 500, false);
		}

		@Bean("bypassingEncoderJwtTokenGeneratorSupport25false")
		public JwtTokenGenerator createBypassingEncoderJwtTokenGeneratorSupport25false() {
			return TokenTester.getJwtTokenGeneratorSupport(new BypassingEncoder(), 25, false);
		}

		@Bean("bypassingEncoderJwtTokenVerifierSupport45false")
		public JwtTokenVerifier createBypassingEncoderJwtTokenVerifierSupport45false() {
			return TokenTester.getJwtTokenVerifierSupport(new BypassingEncoder(), 45, false);
		}

		@Bean
		public JwtTokenStorage createStorage() {
			return new SimpleJwtTokenStorage();
		}

		@Bean
		public UAAUserJacksonModule uaaUserJacksonModule() {
			return new UAAUserJacksonModule();
		}

		@Bean
		public UAASpringJsonHandler createJsonHandler() {
			return new UAASpringJsonHandler();
		}

		@Bean
		public AuthenticationProperties createAuthenticationProperties() {
			return new AuthenticationProperties();
		}

		@Bean
		public TestExtendedJacksonModule createTestExtendedJacksonModule() {
			return new TestExtendedJacksonModule();
		}
	}
}
