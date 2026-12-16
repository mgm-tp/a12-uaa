// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.security.internal;

import java.util.List;

import com.mgmtp.a12.uaa.authentication.security.FilterRegistration;

public class UriAuthorizationFilterRegistration {
	private final List<FilterRegistration> filterRegistrations;

	public UriAuthorizationFilterRegistration(List<FilterRegistration> filterRegistrations) {
		this.filterRegistrations = filterRegistrations;
	}

	public List<FilterRegistration> getFilterRegistrations() {
		return filterRegistrations;
	}
}
