// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;

/**
 * List all possible authentication type supported by the server which can be used in the config properties.
 */
public enum AuthenticationType {
	
	LOCAL,
	SAML,
	ACTIVE_DIRECTORY_LDAP,
	OAUTH2,
	OAUTH2_CLIENT,
	CERTIFICATE,
	API_KEY,
	ANONYMOUS,
	UAA_ACCESS_TOKEN,
	PERSONAL_ACCESS_TOKEN,
	CUSTOM;
	
	public static List<AuthenticationType> fromTypesList(String types) {
		List<AuthenticationType> activeTypes = Arrays.stream(StringUtils.split(types, ","))
			.map(StringUtils::trimToEmpty)
			.map(AuthenticationType::valueOf)
			.collect(Collectors.toList());
		return activeTypes;
	}
	
}
