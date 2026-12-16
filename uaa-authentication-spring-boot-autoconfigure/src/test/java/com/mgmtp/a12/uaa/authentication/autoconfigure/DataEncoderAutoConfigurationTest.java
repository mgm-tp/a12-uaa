// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.autoconfigure;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties.JwtProperties;
import com.mgmtp.a12.uaa.authentication.config.common.EnabledProperty;
import com.mgmtp.a12.uaa.authentication.jwt.encryption.internal.BypassingEncoder;
import com.mgmtp.a12.uaa.authentication.jwt.encryption.internal.DeflateEncoder;
import com.mgmtp.a12.uaa.authentication.jwt.encryption.internal.HuffmanEncoder;

/**
 * The data encoder bean is shared by the token generator and the token verifier, so the flags decide which encoder both use.
 */
@SuppressWarnings("removal")
class DataEncoderAutoConfigurationTest {

	@Test
	void usesTheBypassingEncoderByDefault() {
		Assertions.assertInstanceOf(BypassingEncoder.class, createConfiguration(false, false).dataEncoder());
	}

	@Test
	void usesTheHuffmanEncoderWhenUserCompressionIsEnabled() {
		Assertions.assertInstanceOf(HuffmanEncoder.class, createConfiguration(true, false).dataEncoder());
	}

	@Test
	void usesTheDeflateEncoderWhenTokenCompressionIsEnabled() {
		Assertions.assertInstanceOf(DeflateEncoder.class, createConfiguration(false, true).dataEncoder());
	}

	@Test
	void tokenCompressionTakesPrecedenceOverUserCompression() {
		Assertions.assertInstanceOf(DeflateEncoder.class, createConfiguration(true, true).dataEncoder());
	}

	private AuthenticationAutoConfiguration createConfiguration(boolean compressUser, boolean tokenCompression) {
		AuthenticationAutoconfigProperties properties = new AuthenticationAutoconfigProperties();
		JwtProperties jwtProperties = properties.getAuthentication().getJwt();
		jwtProperties.setCompressUser(new EnabledProperty(compressUser));
		jwtProperties.setTokenCompression(new EnabledProperty(tokenCompression));
		AuthenticationAutoConfiguration configuration = new AuthenticationAutoConfiguration();
		ReflectionTestUtils.setField(configuration, "authenticationAutoconfigProperties", properties);
		return configuration;
	}
}
