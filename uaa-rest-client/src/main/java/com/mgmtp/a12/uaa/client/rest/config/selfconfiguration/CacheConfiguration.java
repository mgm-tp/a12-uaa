// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config.selfconfiguration;

import java.util.LinkedList;
import java.util.List;

public class CacheConfiguration {

	private boolean enabled;
	private List<CacheMappingConfiguration> mapping = new LinkedList<>();

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public List<CacheMappingConfiguration> getMapping() {
		return mapping;
	}

	public void setMapping(List<CacheMappingConfiguration> mapping) {
		this.mapping = mapping;
	}

	@Override
	public String toString() {
		return "CacheConfiguration [enabled=" + enabled + ", mapping=" + mapping + "]";
	}

}
