/*
 * SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
 *
 * Copyright (c) 2012-2026 mgm technology partners GmbH
 *
 * Dual License
 * ------------
 * This source file is part of the mgm A12 Platform and available under
 * a choice of two different licenses:
 *
 * 1. Open-Source License – EUPL v1.2
 *    You may redistribute and/or modify this file under the terms of the
 *    European Union Public License, version 1.2 - see https://eupl.eu/.
 *
 * 2. Commercial License
 *    Alternatively, you may obtain a commercial license from
 *    mgm technology partners GmbH, that permits use of this software
 *    under different terms (including support and maintenance services).
 *
 *    Please contact a12-license@mgm-tp.com for more information.
 *
 * You must select and comply with exactly one of the above license options.
 *
 * Warranty Disclaimer (applies to either option)
 * ----------------------------------------------
 * THIS SOFTWARE IS PROVIDED “AS IS” AND WITHOUT WARRANTY OF ANY KIND,
 * WHETHER EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 * OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
 * NON-INFRINGEMENT, EXCEPT WHERE SUCH DISCLAIMERS ARE HELD TO BE
 * LEGALLY INVALID. SEE THE RESPECTIVE LICENSE TEXT FOR DETAILS.
 */
package com.mgmtp.a12.uaa.authentication.oauth2.internal;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import com.mgmtp.a12.uaa.authentication.AuthenticationProperties;
import com.mgmtp.a12.uaa.authentication.AuthenticationProperties.Oauth2Properties.OauthDiscovery;

/**
 * Builds values for Spring Security's native protected-resource metadata from the UAA configuration.
 */
final class OauthDiscoverySupport {

	private OauthDiscoverySupport() {
	}

	/**
	 * Resolves the authorization servers to advertise. Explicit
	 * {@code oauth-discovery.authorization-servers} wins; otherwise the issuer URIs are collected from
	 * both the UAA tenant configuration ({@code resourceserver.tenants[].jwt.issuer-uri}) and Spring's
	 * own {@code spring.security.oauth2.resourceserver.jwt.issuer-uri}.
	 */
	static List<String> resolveAuthorizationServers(AuthenticationProperties authenticationProperties,
			String springIssuerUri) {
		OauthDiscovery discovery = authenticationProperties.getOauth2().getOauthDiscovery();
		if (CollectionUtils.isNotEmpty(discovery.getAuthorizationServers())) {
			return discovery.getAuthorizationServers();
		}
		List<String> issuerUris = new ArrayList<>();
		authenticationProperties.getOauth2().getResourceserver().getTenants().stream()
			.map(tenant -> tenant.getJwt().getIssuerUri())
			.filter(StringUtils::isNotBlank)
			.forEach(issuerUris::add);
		if (StringUtils.isNotBlank(springIssuerUri)) {
			issuerUris.add(springIssuerUri);
		}
		return issuerUris.stream().distinct().collect(Collectors.toList());
	}
}
