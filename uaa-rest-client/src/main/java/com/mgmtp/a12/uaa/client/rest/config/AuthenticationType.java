// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.client.rest.config;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

/**
 * Indicate available client Authentication methods.  
 *
 */
public enum AuthenticationType {

	LOCAL,
	SAML,
	ACTIVE_DIRECTORY_LDAP,
	DELEGATED,
	OAUTH2,
	CERTIFICATE,
	API_KEY;

	public static List<AuthenticationType> fromTypesList(String types) {
		List<AuthenticationType> activeTypes = Arrays.stream(StringUtils.split(types, ","))
			.map(StringUtils::trimToEmpty)
			.map(AuthenticationType::valueOf)
			.collect(Collectors.toList());
		return activeTypes;
	}

}
