// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal.oauth.internal;

import org.springframework.security.oauth2.jwt.Jwt;

import com.mgmtp.a12.uaa.authentication.principal.AbstractExtendedPrincipal;
import com.mgmtp.a12.uaa.authentication.principal.PropertyExtractor;

public class JwtTokenPropertyExtractor implements PropertyExtractor<Jwt> {

	@Override
	public String extractProperty(AbstractExtendedPrincipal<?> user, Jwt payload, String propertyName) {
		return payload.getClaimAsString(propertyName);
	}

}
