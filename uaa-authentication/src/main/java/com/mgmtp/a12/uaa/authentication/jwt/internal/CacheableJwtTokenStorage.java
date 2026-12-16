// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal;

import java.util.List;
import java.util.Optional;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;

import com.mgmtp.a12.uaa.authentication.internal.CacheStorageType;
import com.mgmtp.a12.uaa.authentication.internal.CacheUtils;
import com.mgmtp.a12.uaa.authentication.jwt.JwtTokenStorage;

public class CacheableJwtTokenStorage implements JwtTokenStorage {

	private JwtTokenStorage tokenStorage;

	public CacheableJwtTokenStorage(JwtTokenStorage tokenStorage, CacheManager cacheManager) {
		this.tokenStorage = tokenStorage;
		CacheUtils.verifyCaches(cacheManager, CacheStorageType.JWT_TOKEN);
	}

	@Override
	@CachePut(value = CacheStorageType.JWT_TOKEN, key = "#token")
	public String storeToken(String token) {
		return tokenStorage.storeToken(token);
	}

	@Cacheable(value = CacheStorageType.JWT_TOKEN, key = "#token", unless = "#result == null")
	@Override
	public Optional<String> loadToken(String token) {
		return tokenStorage.loadToken(token);
	}

	@CacheEvict(value = CacheStorageType.JWT_TOKEN, key = "#token", beforeInvocation = true)
	@Override
	public void deleteToken(String token) {
		tokenStorage.deleteToken(token);
	}

	@Override
	public List<String> loadAllTokens() {
		return tokenStorage.loadAllTokens();
	}
}
