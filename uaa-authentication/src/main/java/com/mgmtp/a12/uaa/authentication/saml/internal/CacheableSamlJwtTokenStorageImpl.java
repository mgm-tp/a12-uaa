// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml.internal;

import java.util.Optional;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;

import com.mgmtp.a12.uaa.authentication.internal.CacheStorageType;
import com.mgmtp.a12.uaa.authentication.internal.CacheUtils;
import com.mgmtp.a12.uaa.authentication.saml.SamlJwtTokenData;
import com.mgmtp.a12.uaa.authentication.saml.SamlJwtTokenStorage;

public class CacheableSamlJwtTokenStorageImpl implements SamlJwtTokenStorage {

	private SamlJwtTokenStorage samlJwtTokenStorage;

	public CacheableSamlJwtTokenStorageImpl(SamlJwtTokenStorage samlJwtTokenStorage, CacheManager cacheManager) {
		this.samlJwtTokenStorage = samlJwtTokenStorage;
		CacheUtils.verifyCaches(cacheManager, CacheStorageType.SAML_JWT_TOKEN);
	}

	@Override
	@CachePut(value = CacheStorageType.SAML_JWT_TOKEN, key = "#sessionId")
	public SamlJwtTokenData storeJwtToken(String sessionId, SamlJwtTokenData accessTokenData) {
		return samlJwtTokenStorage.storeJwtToken(sessionId, accessTokenData);
	}

	@Override
	@Cacheable(value = CacheStorageType.SAML_JWT_TOKEN, key = "#sessionId", unless = "#result == null")
	public Optional<SamlJwtTokenData> loadAccessTokenBySessionId(String sessionId) {
		return samlJwtTokenStorage.loadAccessTokenBySessionId(sessionId);
	}
	
	@Override
	@Cacheable(value = CacheStorageType.SAML_JWT_TOKEN, key = "#accessToken", unless = "#result == null")
	public Optional<SamlJwtTokenData> loadAccessToken(String accessToken) {
		return samlJwtTokenStorage.loadAccessToken(accessToken);
	}

	@Override
	@CacheEvict(value = CacheStorageType.SAML_JWT_TOKEN, key = "#sessionId", beforeInvocation = true)
	public void deleteAccessToken(String sessionId) {
		samlJwtTokenStorage.deleteAccessToken(sessionId);
	}

}
