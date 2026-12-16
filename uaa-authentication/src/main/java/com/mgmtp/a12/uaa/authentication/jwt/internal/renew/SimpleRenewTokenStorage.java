// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.jwt.internal.renew;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.mgmtp.a12.uaa.authentication.jwt.RenewTokenStorage;

public class SimpleRenewTokenStorage implements RenewTokenStorage {

	private final Map<String, String> codeChallengeStored = new ConcurrentHashMap<>();
	private final Map<String, String> codeStored = new ConcurrentHashMap<>();
	private final Map<String, String> tokenHintStored = new ConcurrentHashMap<>();

	@Override
	public String storeCodeChallenge(String codeChallenge, String expiration) {
		codeChallengeStored.put(codeChallenge, expiration);
		return expiration;
	}

	@Override
	public Optional<String> loadCodeChallenge(String codeChallenge) {
		return Optional.ofNullable(codeChallengeStored.get(codeChallenge));
	}

	@Override
	public Map<String, String> getCodeChallengeStored() {
		return codeChallengeStored;
	}

	@Override
	public void removeCodeChallenge(String codeChallenge) {
		codeChallengeStored.remove(codeChallenge);
	}

	@Override
	public String storeCode(String code, String expiration) {
		codeStored.put(code, expiration);
		return expiration;
	}

	@Override
	public Optional<String> loadCode(String code) {
		return Optional.ofNullable(codeStored.get(code));
	}

	@Override
	public void removeCode(String code) {
		codeStored.remove(code);
	}

	@Override
	public Map<String, String> getCodeStored() {
		return codeStored;
	}

	@Override
	public String storeTokenHint(String code, String tokenHint) {
		tokenHintStored.put(code, tokenHint);
		return tokenHint;
	}

	@Override
	public Optional<String> loadTokenHintByCode(String code) {
		return Optional.ofNullable(tokenHintStored.get(code));
	}

	@Override
	public void removeTokenHint(String code) {
		tokenHintStored.remove(code);
	}

	@Override
	public Map<String, String> getTokenHintStored() {
		return tokenHintStored;
	}

}
