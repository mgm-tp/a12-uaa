// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.schema.internal.location;

import java.util.Objects;

import tools.jackson.core.TokenStreamLocation;

public class LocationDetails {
	private final TokenStreamLocation start;
	private final TokenStreamLocation end;

	public LocationDetails(TokenStreamLocation tokenLocation, TokenStreamLocation currentLocation) {
		this.start = tokenLocation;
		this.end = currentLocation;
	}

	public int getStartLineNumber() {
		return Objects.nonNull(start) ? start.getLineNr() : 1;
	}

	public int getStartColumnNumber() {
		return Objects.nonNull(start) ? start.getColumnNr() : 1;
	}
}
