// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.config.client.properties;

import java.util.LinkedList;
import java.util.List;

public class CacheProperties {

	private boolean enabled = false;
	private List<CacheMappingProperties> mapping = new LinkedList<>();

	public List<CacheMappingProperties> getMapping() {
		return mapping;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public void setMapping(List<CacheMappingProperties> mapping) {
		this.mapping = mapping;
	}

	@Override
	public String toString() {
		return "CacheProperties [mapping=" + mapping + "]";
	}

}
