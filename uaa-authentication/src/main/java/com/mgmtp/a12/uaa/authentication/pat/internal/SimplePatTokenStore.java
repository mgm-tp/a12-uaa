// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.pat.internal;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mgmtp.a12.uaa.authentication.pat.PatTokenRecord;
import com.mgmtp.a12.uaa.authentication.pat.PatTokenStore;

public class SimplePatTokenStore implements PatTokenStore {

	private static final Logger LOGGER = LoggerFactory.getLogger(SimplePatTokenStore.class);

	private final Map<String, PatTokenRecord> store = new ConcurrentHashMap<>();

	public SimplePatTokenStore() {
		LOGGER.warn("SimplePatTokenStore is active — in-memory only, not suitable for production.");
	}

	@Override
	public void store(PatTokenRecord record) {
		store.put(record.getTokenId(), record);
	}

	@Override
	public Optional<PatTokenRecord> findById(String tokenId) {
		return Optional.ofNullable(store.get(tokenId));
	}

	@Override
	public List<PatTokenRecord> findByUsername(String username) {
		return store.values().stream()
				.filter(r -> r.getUsername().equals(username))
				.collect(Collectors.toList());
	}

	@Override
	public void update(PatTokenRecord record) {
		store.put(record.getTokenId(), record);
	}

	/**
	 * Removes the records that died before the cutoff — {@code expiresAt} for an expired record, {@code revokedAt} for a
	 * revoked one. A revoked record without a {@code revokedAt} is kept.
	 */
	@Override
	public int deleteExpired(Instant cutoff) {
		List<String> toRemove = store.values().stream()
				.filter(r -> deadSince(r) != null && deadSince(r).isBefore(cutoff))
				.map(PatTokenRecord::getTokenId)
				.collect(Collectors.toList());
		toRemove.forEach(store::remove);
		return toRemove.size();
	}

	private static Instant deadSince(PatTokenRecord record) {
		return record.isRevoked() ? record.getRevokedAt() : record.getExpiresAt();
	}
}
