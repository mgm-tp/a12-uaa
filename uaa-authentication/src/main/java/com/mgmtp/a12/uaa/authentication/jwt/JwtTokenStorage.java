// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt;

import java.util.List;
import java.util.Optional;

public interface JwtTokenStorage {

	String storeToken(String token);

	Optional<String> loadToken(String token);

	void deleteToken(String token);

	List<String> loadAllTokens();

}