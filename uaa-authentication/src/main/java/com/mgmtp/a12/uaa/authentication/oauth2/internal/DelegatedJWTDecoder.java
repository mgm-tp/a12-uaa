// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.oauth2.internal;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;

public class DelegatedJWTDecoder implements JwtDecoder {

	private static final Logger LOGGER = LoggerFactory.getLogger(DelegatedJWTDecoder.class);

	private List<JwtDecoder> jwtDecoders;

	public DelegatedJWTDecoder(JwtDecoder... jwtDecoders) {
		super();
		this.jwtDecoders = Arrays.asList(jwtDecoders);
	}

	@Override
	public Jwt decode(String token) throws JwtException {
		List<String> failures = new ArrayList<>(jwtDecoders.size());
		Exception firstFailure = null;
		for (JwtDecoder decoder : jwtDecoders) {
			String decoderName = decoder.getClass().getName();
			try {
				return decoder.decode(token);
			} catch (Exception e) {
				if (firstFailure == null) {
					firstFailure = e;
				}
				failures.add("[%s: %s]".formatted(decoderName, e.getMessage()));
				LOGGER.debug("The jwtDecoder [{}] was not able to decode the token", decoderName, e);
			}
		}
		LOGGER.warn("None of the [{}] configured jwtDecoders was able to decode the token. Failures: {}",
			jwtDecoders.size(), String.join(", ", failures));
		throw new BadJwtException(
			("Have not found any proper jwtDecoder which successfully decode for the input token."
				+ " Tried [%d] jwtDecoder(s), the reason of each failure is in the server log.")
					.formatted(jwtDecoders.size()),
			firstFailure);
	}
}
