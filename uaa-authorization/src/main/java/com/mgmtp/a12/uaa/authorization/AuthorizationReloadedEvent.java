// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization;

import java.time.Instant;

/**
 * Indicate that authorization file has been reloaded.
 *
 */
public class AuthorizationReloadedEvent {

	private Instant date = Instant.now();

	public Instant getDate() {
		return date;
	}
}
