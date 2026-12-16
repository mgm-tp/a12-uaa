// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mgmtp.a12.uaa.authentication.jwt.JwtTokenStorage;
import com.mgmtp.a12.uaa.authentication.log.internal.SensitiveValues;

public class SimpleJwtTokenStorage implements JwtTokenStorage {

	private static final Logger LOGGER = LoggerFactory.getLogger(SimpleJwtTokenStorage.class);

	static Set<String> storedTokens = ConcurrentHashMap.newKeySet();

	@Override
	public String storeToken(String token) {
		if (!storedTokens.contains(token)) {
			LOGGER.info("JWT token [{}] get invalidated", SensitiveValues.maskToken(token));
			storedTokens.add(token);
		}
		return token;
	}

	@Override
	public Optional<String> loadToken(String token) {
		return storedTokens.contains(token) ? Optional.of(token) : Optional.empty();
	}

	@Override
	public void deleteToken(String token) {
		storedTokens.remove(token);
	}

	@Override
	public List<String> loadAllTokens() {
		return storedTokens.stream().collect(Collectors.toList());
	}
}
