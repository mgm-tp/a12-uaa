// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml;

import java.time.Instant;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public interface AuthorizationCodeStorage {

	Map<String, AuthorizationCodeData> samlAuthorizationCodeMap = new ConcurrentHashMap<>();

	default String storeAuthorizationCode(String authorizationCode, String accessToken) {
		AuthorizationCodeData authorizationCodeData =
			new AuthorizationCodeData.Builder(authorizationCode, accessToken).withGeneratedTime(Instant.now()).build();
		samlAuthorizationCodeMap.put(authorizationCode, authorizationCodeData);
		return accessToken;
	}

	default Optional<String> loadAccessTokenByAuthorizationCode(String authorizationCode) {
		AuthorizationCodeData authorizationCodeData = samlAuthorizationCodeMap.get(authorizationCode);
		return authorizationCodeData != null ? Optional.of(authorizationCodeData.getAccessToken()) : Optional.empty();
	}

	default void deleteAuthorizationCode(String authorizationCode) {
		samlAuthorizationCodeMap.remove(authorizationCode);
	}

	default Collection<AuthorizationCodeData> loadAll() {
		return samlAuthorizationCodeMap.values();
	}
}
