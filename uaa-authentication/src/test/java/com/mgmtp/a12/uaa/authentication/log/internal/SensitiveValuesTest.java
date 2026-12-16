// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.log.internal;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SensitiveValuesTest {

	private static final String TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiJ9.signature-ending-ABCD1234";

	@Test
	public void maskTokenKeepsLastEightCharacters() {
		assertEquals("...ABCD1234", SensitiveValues.maskToken(TOKEN));
	}

	@Test
	public void maskSecretKeepsLastFourCharacters() {
		assertEquals("...9876", SensitiveValues.maskSecret("a-long-client-secret-9876"));
	}

	@Test
	public void nullValueIsRenderedAsNull() {
		assertEquals("null", SensitiveValues.maskToken(null));
		assertEquals("null", SensitiveValues.maskSecret(null));
	}

	@Test
	public void shortValueIsFullyMasked() {
		assertEquals("*****", SensitiveValues.maskSecret("short-secret"));
		assertEquals("*****", SensitiveValues.maskToken("accessToken"));
		assertEquals("*****", SensitiveValues.maskSecret(""));
	}

	@Test
	public void valueIsRevealedFromFourTimesTheVisibleLength() {
		assertEquals("*****", SensitiveValues.suffix("x".repeat(15), 4));
		assertEquals("...xxxx", SensitiveValues.suffix("x".repeat(16), 4));
	}

	@Test
	public void nonPositiveVisibleLengthMasksValue() {
		assertEquals("*****", SensitiveValues.suffix(TOKEN, 0));
		assertEquals("*****", SensitiveValues.suffix(TOKEN, -1));
	}
}
