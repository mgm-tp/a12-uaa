// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal;

import org.springframework.security.core.userdetails.UserDetails;

import com.mgmtp.a12.uaa.authentication.jwt.JwtTokenData;

/**
 * Creates a principal from access token. 
 * 
 * @param <T> principal type
 */
public interface PrincipalCreator<T extends UserDetails> {

	T createPrincipal(JwtTokenData tokenData);

}
