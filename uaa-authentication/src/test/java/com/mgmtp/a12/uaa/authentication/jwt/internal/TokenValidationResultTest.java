// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;
import org.slf4j.event.Level;
import org.slf4j.spi.LoggingEventBuilder;

import com.mgmtp.a12.uaa.authentication.jwt.internal.JwtTokenVerifier.TokenValidationResult;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TokenValidationResultTest {

	@Mock
	private Logger logger;

	@Mock
	private LoggingEventBuilder loggingEventBuilder;

	@Test
	public void allChecksPassingIsValid() {
		TokenValidationResult result = new TokenValidationResult(false, false, false, false, false, null);
		assertTrue(result.valid());
	}

	@Test
	public void expiredTokenIsInvalid() {
		TokenValidationResult result = new TokenValidationResult(false, false, true, false, false, null);
		assertFalse(result.valid());
		assertTrue(result.expired());
	}

	@Test
	public void loggedOutTokenIsInvalid() {
		TokenValidationResult result = new TokenValidationResult(false, false, false, true, false, null);
		assertFalse(result.valid());
		assertTrue(result.loggedOut());
	}

	@Test
	public void malformedTokenIsInvalid() {
		TokenValidationResult result = new TokenValidationResult(true, false, false, false, false, null);
		assertFalse(result.valid());
		assertTrue(result.malformed());
	}

	@Test
	public void parsingFailureKeepsCause() {
		RuntimeException cause = new RuntimeException("boom");
		TokenValidationResult result = new TokenValidationResult(false, false, false, false, true, cause);
		assertFalse(result.valid());
		assertTrue(result.parsingFailed());
		assertSame(cause, result.cause());
	}

	@Test
	public void doErrorLogDoesNotLogForValidToken() {
		TokenValidationResult result = new TokenValidationResult(false, false, false, false, false, null);
		result.doErrorLog(logger, Level.WARN, "should not be logged");
		verifyNoInteractions(logger);
	}

	@Test
	public void doErrorLogWritesSingleEntryWithoutCause() {
		when(logger.atLevel(Level.WARN)).thenReturn(loggingEventBuilder);
		TokenValidationResult result = new TokenValidationResult(false, false, true, false, false, null);

		result.doErrorLog(logger, Level.WARN, "Token rejected");

		verify(loggingEventBuilder).log("Token rejected " + result.describe());
		verify(loggingEventBuilder, never()).setCause(any());
	}

	@Test
	public void doErrorLogAttachesCauseWhenParsingFailed() {
		RuntimeException cause = new RuntimeException("boom");
		when(logger.atLevel(Level.WARN)).thenReturn(loggingEventBuilder);
		when(loggingEventBuilder.setCause(cause)).thenReturn(loggingEventBuilder);
		TokenValidationResult result = new TokenValidationResult(false, false, false, false, true, cause);

		result.doErrorLog(logger, Level.WARN, "Token rejected");

		verify(loggingEventBuilder).setCause(cause);
		verify(loggingEventBuilder).log("Token rejected " + result.describe());
	}
}
