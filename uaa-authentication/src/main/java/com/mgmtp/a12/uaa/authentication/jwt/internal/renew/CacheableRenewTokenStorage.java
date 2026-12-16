// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal.renew;

import java.util.Map;
import java.util.Optional;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;

import com.mgmtp.a12.uaa.authentication.internal.CacheStorageType;
import com.mgmtp.a12.uaa.authentication.jwt.RenewTokenStorage;

public class CacheableRenewTokenStorage implements RenewTokenStorage {

	private RenewTokenStorage renewTokenStorage;

	public CacheableRenewTokenStorage(RenewTokenStorage renewTokenStorage, CacheManager cacheManager) {
		this.renewTokenStorage = renewTokenStorage;
		verifyCache(cacheManager, CacheStorageType.EXCHANGE_CODE_CHALLENGE);
		verifyCache(cacheManager, CacheStorageType.EXCHANGE_CODE);
		verifyCache(cacheManager, CacheStorageType.EXCHANGE_TOKEN_HINT);
	}

	private void verifyCache(CacheManager cacheManager, String cacheName) {
		Cache cache = cacheManager.getCache(cacheName);
		Optional.ofNullable(cache).orElseThrow(() -> new RuntimeException("Please define cache with name [%s].".formatted(cacheName)));
	}

	@CachePut(value = CacheStorageType.EXCHANGE_CODE_CHALLENGE, key = "#codeChallenge")
	@Override
	public String storeCodeChallenge(String codeChallenge, String expiration) {
		return renewTokenStorage.storeCodeChallenge(codeChallenge, expiration);
	}

	@Cacheable(value = CacheStorageType.EXCHANGE_CODE_CHALLENGE, key = "#codeChallenge", unless = "#result == null")
	@Override
	public Optional<String> loadCodeChallenge(String codeChallenge) {
		return renewTokenStorage.loadCodeChallenge(codeChallenge);
	}

	@CacheEvict(value = CacheStorageType.EXCHANGE_CODE_CHALLENGE, key = "#codeChallenge", beforeInvocation = true)
	@Override
	public void removeCodeChallenge(String codeChallenge) {
		renewTokenStorage.removeCodeChallenge(codeChallenge);
	}

	@Override
	public Map<String, String> getCodeChallengeStored() {
		return renewTokenStorage.getCodeChallengeStored();
	}

	@CachePut(value = CacheStorageType.EXCHANGE_CODE, key = "#code")
	@Override
	public String storeCode(String code, String expiration) {
		return renewTokenStorage.storeCode(code, expiration);
	}

	@Cacheable(value = CacheStorageType.EXCHANGE_CODE, key = "#code", unless = "#result == null")
	@Override
	public Optional<String> loadCode(String code) {
		return renewTokenStorage.loadCode(code);
	}

	@CacheEvict(value = CacheStorageType.EXCHANGE_CODE, key = "#code", beforeInvocation = true)
	@Override
	public void removeCode(String code) {
		renewTokenStorage.removeCode(code);
	}

	@Override
	public Map<String, String> getCodeStored() {
		return renewTokenStorage.getCodeStored();
	}

	@CachePut(value = CacheStorageType.EXCHANGE_TOKEN_HINT, key = "#code")
	@Override
	public String storeTokenHint(String code, String tokenHint) {
		return renewTokenStorage.storeTokenHint(code, tokenHint);
	}

	@Cacheable(value = CacheStorageType.EXCHANGE_TOKEN_HINT, key = "#code", unless = "#result == null")
	@Override
	public Optional<String> loadTokenHintByCode(String code) {
		return renewTokenStorage.loadTokenHintByCode(code);
	}

	@CacheEvict(value = CacheStorageType.EXCHANGE_TOKEN_HINT, key = "#code", beforeInvocation = true)
	@Override
	public void removeTokenHint(String code) {
		renewTokenStorage.removeTokenHint(code);
	}

	@Override
	public Map<String, String> getTokenHintStored() {
		return renewTokenStorage.getTokenHintStored();
	}

}
