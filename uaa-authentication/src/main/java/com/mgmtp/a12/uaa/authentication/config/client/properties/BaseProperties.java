// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.config.client.properties;

import java.util.Arrays;

import com.mgmtp.a12.uaa.authentication.config.common.UrlProperty;

public abstract class BaseProperties {
	private UrlProperty applicationBase = new UrlProperty("http://localhost:8080");
	private UrlProperty uaaBase = new UrlProperty("http://localhost:8080");
	private String authorizationDataStore;
	private String[] excludedDelegatedContexts;

	public UrlProperty getApplicationBase() {
		return applicationBase;
	}

	public void setApplicationBase(UrlProperty applicationBase) {
		this.applicationBase = applicationBase;
	}

	public UrlProperty getUaaBase() {
		return uaaBase;
	}

	public void setUaaBase(UrlProperty uaaBase) {
		this.uaaBase = uaaBase;
	}

	public String getAuthorizationDataStore() {
		return authorizationDataStore;
	}

	public void setAuthorizationDataStore(String authorizationDataStore) {
		this.authorizationDataStore = authorizationDataStore;
	}

	public String[] getExcludedDelegatedContexts() {
		return excludedDelegatedContexts;
	}

	public void setExcludedDelegatedContexts(String[] excludedDelegatedContexts) {
		this.excludedDelegatedContexts = excludedDelegatedContexts;
	}

	@Override
	public String toString() {
		return "BaseProperties{" +
			"applicationBase='" + applicationBase + '\'' +
			", uaaBase='" + uaaBase + '\'' +
			", authorizationDataStore='" + authorizationDataStore + '\'' +
			", excludedDelegatedContexts=" + Arrays.toString(excludedDelegatedContexts) +
			'}';
	}
}
