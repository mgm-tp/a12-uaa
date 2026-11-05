/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED "AS IS" AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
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
