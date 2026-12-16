// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.schema.internal.location;

import tools.jackson.core.TokenStreamLocation;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

public class LocationObjectNode extends ObjectNode implements LocationProvider {
	private final LocationDetails locationDetails;

	public LocationObjectNode(JsonNodeFactory value, TokenStreamLocation tokenLocation, TokenStreamLocation currentLocation) {
		super(value);
		this.locationDetails = new LocationDetails(tokenLocation, currentLocation);
	}

	@Override
	public LocationDetails getLocationDetails() {
		return this.locationDetails;
	}
}
