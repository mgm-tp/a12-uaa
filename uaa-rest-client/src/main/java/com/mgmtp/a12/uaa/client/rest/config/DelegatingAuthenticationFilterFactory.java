// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config;

import java.util.Optional;

import com.mgmtp.a12.uaa.client.rest.auth.DelegatingAuthenticationFilter;
import com.mgmtp.a12.uaa.client.rest.config.properties.UAARestClientProperties;

public class DelegatingAuthenticationFilterFactory {

	public static DelegatingAuthenticationFilter createDelegatingAuthenticationFilter(UAARestClientProperties configuration) {
		String[] excludedContexts = Optional.ofNullable(configuration.getDelegatedModeConfiguration()).map(a -> a.getExcludedContexts()).orElse(new String[0]);
		return new DelegatingAuthenticationFilter(configuration.getAuthorizationHeaderName(), excludedContexts);
	}

}
