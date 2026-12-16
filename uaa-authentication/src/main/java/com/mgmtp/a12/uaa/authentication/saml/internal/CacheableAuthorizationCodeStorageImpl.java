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
import com.mgmtp.a12.uaa.authentication.saml.AuthorizationCodeStorage;

public class CacheableAuthorizationCodeStorageImpl implements AuthorizationCodeStorage {

	private AuthorizationCodeStorage authorizationCodeStorage;

	public CacheableAuthorizationCodeStorageImpl(AuthorizationCodeStorage authorizationCodeStorage, CacheManager cacheManager) {
		this.authorizationCodeStorage = authorizationCodeStorage;
		CacheUtils.verifyCaches(cacheManager, CacheStorageType.SAML_AUTHORIZATION_CODE);
	}

	@Override
	@CachePut(value = CacheStorageType.SAML_AUTHORIZATION_CODE, key = "#authorizationCode")
	public String storeAuthorizationCode(String authorizationCode, String accessToken) {
		authorizationCodeStorage.storeAuthorizationCode(authorizationCode, accessToken);
		return accessToken;
	}

	@Override
	@Cacheable(value = CacheStorageType.SAML_AUTHORIZATION_CODE, key = "#authorizationCode", unless = "#result == null")
	public Optional<String> loadAccessTokenByAuthorizationCode(String authorizationCode) {
		return authorizationCodeStorage.loadAccessTokenByAuthorizationCode(authorizationCode);
	}

	@Override
	@CacheEvict(value = CacheStorageType.SAML_AUTHORIZATION_CODE, key = "#authorizationCode", beforeInvocation = true)
	public void deleteAuthorizationCode(String authorizationCode) {
		authorizationCodeStorage.deleteAuthorizationCode(authorizationCode);
	}

}
