// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.oauth2;

import java.util.Collection;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

/**
 * Converter from JWT token into collection of granted authorities.
 * <p>
 * This is just marker interface to make dependency injection working properly. 
 *
 */
public interface Oauth2GrantedAuthorityConverter extends Converter<Jwt, Collection<GrantedAuthority>> {

}
