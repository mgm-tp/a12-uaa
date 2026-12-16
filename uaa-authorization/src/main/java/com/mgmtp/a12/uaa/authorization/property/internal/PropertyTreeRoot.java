// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authorization.property.internal;

import java.util.Collection;
import java.util.LinkedList;

public class PropertyTreeRoot extends PropertyTree {

	private static final String ROOT = "ROOT";
	private Collection<String> masking = new LinkedList<>();
	private Collection<String> properties = new LinkedList<>();

	public PropertyTreeRoot(Collection<String> masking, Collection<String> properties) {
		super(ROOT);
		this.masking = masking;
		this.properties = properties;
	}

	public Collection<String> getMasking() {
		return masking;
	}

	public Collection<String> getProperties() {
		return properties;
	}

}
