// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.schema.internal.location;

import tools.jackson.core.TokenStreamLocation;
import tools.jackson.databind.node.BooleanNode;

public class LocationBooleanNode extends BooleanNode implements LocationProvider {
	private final LocationDetails locationDetails;

	public LocationBooleanNode(boolean value, TokenStreamLocation tokenLocation, TokenStreamLocation currentLocation) {
		super(value);
		this.locationDetails = new LocationDetails(tokenLocation, currentLocation);
	}

	@Override
	public LocationDetails getLocationDetails() {
		return this.locationDetails;
	}
}
