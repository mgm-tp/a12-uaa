// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt;

import java.util.Map;
import java.util.Optional;

public interface RenewTokenStorage {

	String storeCodeChallenge(String codeChallenge, String expiration);

	Optional<String> loadCodeChallenge(String codeChallenge);

	void removeCodeChallenge(String codeChallenge);

	Map<String, String> getCodeChallengeStored();

	String storeCode(String code, String expiration);

	Optional<String> loadCode(String code);

	void removeCode(String code);

	Map<String, String> getCodeStored();

	String storeTokenHint(String code, String tokenHint);

	Optional<String> loadTokenHintByCode(String code);

	void removeTokenHint(String code);

	Map<String, String> getTokenHintStored();

}
