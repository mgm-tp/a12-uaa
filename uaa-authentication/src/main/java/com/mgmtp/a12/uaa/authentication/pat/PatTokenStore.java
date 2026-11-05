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
package com.mgmtp.a12.uaa.authentication.pat;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Persistence of the personal access token records. UAA ships an in-memory implementation for development only —
 * production applications declare a bean of this type backed by their own storage.
 * <p>
 * Implementations must tolerate concurrent access from every instance of a clustered application.
 */
public interface PatTokenStore {

	/**
	 * Persists a newly created token record.
	 *
	 * @param record the record to store
	 */
	void store(PatTokenRecord record);

	/**
	 * Looks up a token record by its id. Called on every request that presents a token.
	 *
	 * @param tokenId identifier of the token
	 * @return the record, or empty when the id is unknown
	 */
	Optional<PatTokenRecord> findById(String tokenId);

	/**
	 * @param username owner of the tokens
	 * @return all token records of that user, including revoked and expired ones
	 */
	List<PatTokenRecord> findByUsername(String username);

	/**
	 * Persists a changed token record — a revocation, a rename or the last usage timestamp.
	 *
	 * @param record the record to update
	 */
	void update(PatTokenRecord record);

	/**
	 * Deletes the token records that died before {@code cutoff}, judged by {@code expiresAt} for an expired record and
	 * by {@code revokedAt} for a revoked one. Called by the optional clean-up job with
	 * {@code now - mgmtp.a12.uaa.authentication.pat.cleanup.retention}.
	 * <p>
	 * Deleting is not mandatory: a deployment that has to keep the records may implement this as a no-op or report.
	 *
	 * @param cutoff records that died before this instant may be deleted
	 * @return number of deleted records
	 */
	int deleteExpired(Instant cutoff);
}
