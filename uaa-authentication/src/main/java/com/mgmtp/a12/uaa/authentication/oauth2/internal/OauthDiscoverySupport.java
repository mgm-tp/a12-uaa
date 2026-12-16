// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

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
