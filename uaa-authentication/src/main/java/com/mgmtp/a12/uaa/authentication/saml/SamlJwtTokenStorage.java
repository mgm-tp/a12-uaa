// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.saml;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public interface SamlJwtTokenStorage {

	Map<String, SamlJwtTokenData> samlSessionTokenMap = new ConcurrentHashMap<>();
	Map<String, SamlJwtTokenData> samlTokenMap = new ConcurrentHashMap<>();

	default SamlJwtTokenData storeJwtToken(String sessionId, SamlJwtTokenData accessTokenData) {
		removeTokenWhenExists(sessionId);

		samlSessionTokenMap.put(sessionId, accessTokenData);
		samlTokenMap.put(accessTokenData.getAccessToken(), accessTokenData);
		return accessTokenData;
	}

	default Optional<SamlJwtTokenData> loadAccessTokenBySessionId(String sessionId) {
		return Optional.ofNullable(samlSessionTokenMap.get(sessionId));
	}

	default Optional<SamlJwtTokenData> loadAccessToken(String accessToken) {
		return Optional.ofNullable(samlTokenMap.get(accessToken));
	}

	default Collection<SamlJwtTokenData> loadAll() {
		return samlSessionTokenMap.values();
	}

	default void deleteAccessToken(String sessionId) {
		removeTokenWhenExists(sessionId);
		samlSessionTokenMap.remove(sessionId);
	}

	private void removeTokenWhenExists(String sessionId) {
		Optional.ofNullable(samlSessionTokenMap.get(sessionId))
			.ifPresent(data -> samlTokenMap.remove(data.getAccessToken()));
	}
}
