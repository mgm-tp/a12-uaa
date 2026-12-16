// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config.selfconfiguration;

public class CacheMappingConfiguration {

	private String cachePathPattern;
	private String regionPattern;
	private String staticName;

	public String getCachePathPattern() {
		return cachePathPattern;
	}

	public void setCachePathPattern(String cachePathPattern) {
		this.cachePathPattern = cachePathPattern;
	}

	public String getRegionPattern() {
		return regionPattern;
	}

	public void setRegionPattern(String regionPattern) {
		this.regionPattern = regionPattern;
	}

	public String getStaticName() {
		return staticName;
	}

	public void setStaticName(String staticName) {
		this.staticName = staticName;
	}

	@Override
	public String toString() {
		return "CacheMappingConfiguration [cachePathPattern=" + cachePathPattern + ", regionPattern=" + regionPattern + ", staticName=" + staticName + "]";
	}

}
