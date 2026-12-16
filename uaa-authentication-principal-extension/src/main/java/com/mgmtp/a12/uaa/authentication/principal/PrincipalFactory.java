// SPDX-License-Identifier: EUPL-1.2 OR LicenseRef-commercial
// Copyright (c) 2012-2026 mgm technology partners GmbH
// See LICENSE file for details. For commercial licensing: a12-license@mgm-tp.com

package com.mgmtp.a12.uaa.authentication.principal;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;

/**
 * Factory for creation a principal instance. User type must extend base type {@link AbstractExtendedPrincipal}.  
 *
 */
public interface PrincipalFactory {

	<T extends AbstractExtendedPrincipal<?>> T createPrincipal(String userName, Collection<? extends GrantedAuthority> authorities);

	<T extends AbstractExtendedPrincipal<?>> T createPrincipal(String userName, String password, Collection<? extends GrantedAuthority> authorities,
		Object extendedPrincipalData);

}
